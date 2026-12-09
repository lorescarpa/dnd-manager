package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.DamageRequest;
import it.lorenzoscarpa.dnd.api.model.DamageResult;
import it.lorenzoscarpa.dnd.api.model.FeatureUseRequest;
import it.lorenzoscarpa.dnd.api.model.FeatureUseResult;
import it.lorenzoscarpa.dnd.api.model.LongRestRequest;
import it.lorenzoscarpa.dnd.api.model.ShortRestRequest;
import it.lorenzoscarpa.dnd.api.model.SpellCastRequest;
import it.lorenzoscarpa.dnd.api.model.SpellCastResult;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.srd.CatalogSpellDetails;
import it.lorenzoscarpa.dnd.srd.SrdCatalog;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Combat actions on hit points and state, rests and uses of custom features (docs/domain.md,
 * "Combattimento"). Only the owner may use them: readers get 403, everyone else 404, as for the
 * PUT of the character.
 *
 * <p>Every action loads the character with a row lock ({@link CharacterRepository#findByIdForUpdate})
 * instead of checking a version sent by the client: concurrent actions wait for each other. They
 * still increment the version when something changes, so a PUT based on an older read gets 409.
 *
 * <p>Concentration starts by casting a concentration spell and ends on request, with a long rest
 * and whenever an action leaves the character at 0 HP, dead or incapacitated (checked once, in
 * {@link #save}).
 */
@Service
public class CombatService {

	private final CharacterRepository characterRepository;
	private final CharacterSpellDataLoader spellDataLoader;
	private final CharacterFeatureDataLoader featureDataLoader;
	private final SrdCatalog srdCatalog;

	CombatService(CharacterRepository characterRepository, CharacterSpellDataLoader spellDataLoader,
			CharacterFeatureDataLoader featureDataLoader, SrdCatalog srdCatalog) {
		this.characterRepository = characterRepository;
		this.spellDataLoader = spellDataLoader;
		this.featureDataLoader = featureDataLoader;
		this.srdCatalog = srdCatalog;
	}

	@Transactional
	public DamageResult takeDamage(UUID characterId, DamageRequest request, UUID userId) {
		CharacterEntity character = lockOwned(characterId, userId);
		CharacterFeatureData featureData = featureDataLoader.load(character);
		FeatureCombatRules.Survival survival = new FeatureCombatRules.Survival(request.getRelentlessRageSave(),
				Boolean.TRUE.equals(request.getUseRelentlessEndurance()));
		FeatureCombatRules.checkSurvival(survival, featureData.featureIds());
		VitalState before = character.vitalState();
		CombatRules.DamageOutcome outcome = CombatRules.takeDamage(before, request.getAmount(),
				DamageType.valueOf(request.getDamageType().name()), Boolean.TRUE.equals(request.getCritical()),
				PassiveEffects.defenses(featureData.passiveOwner(character)), effectiveMaxHp(character));
		FeatureCombatRules.DamageOutcome survived = FeatureCombatRules.survive(before, outcome.state(), survival,
				character.getActiveEffects(), featureData.resources(), character.getResourceUses());
		survived.resourceUses().forEach(character::setResourceUsed);
		character.applyVitalState(survived.state());
		CharacterSheet sheet = save(character); // ends the concentration and the effects at 0 HP or dead
		int damage = outcome.damageAfterDefenses();
		return new DamageResult()
				.character(sheet)
				.damageAfterDefenses(damage)
				.temporaryHpLost(outcome.temporaryHpLost())
				// the HP really lost: Relentless Rage and Relentless Endurance leave 1
				.hpLost(before.currentHp() - survived.state().currentHp())
				.concentrationCheckDc(sheet.getConcentration() != null && damage > 0
						? CombatRules.concentrationCheckDc(damage)
						: null)
				.relentlessEnduranceUsed(survived.relentlessEnduranceUsed())
				.relentlessRageUsed(survived.relentlessRageUsed());
	}

	@Transactional
	public CharacterSheet heal(UUID characterId, int amount, UUID userId) {
		return changeVitalState(characterId, userId,
				(character, state) -> CombatRules.heal(state, amount, effectiveMaxHp(character)));
	}

	@Transactional
	public CharacterSheet setTemporaryHp(UUID characterId, int amount, UUID userId) {
		return changeVitalState(characterId, userId, (character, state) -> CombatRules.setTemporaryHp(state, amount));
	}

	@Transactional
	public CharacterSheet rollDeathSave(UUID characterId, int roll, UUID userId) {
		return changeVitalState(characterId, userId, (character, state) -> CombatRules.rollDeathSave(state, roll));
	}

	@Transactional
	public CharacterSheet stabilize(UUID characterId, UUID userId) {
		return changeVitalState(characterId, userId, (character, state) -> CombatRules.stabilize(state));
	}

	@Transactional
	public CharacterSheet revive(UUID characterId, UUID userId) {
		return changeVitalState(characterId, userId,
				(character, state) -> CombatRules.revive(state, character.getExhaustion()));
	}

	@Transactional
	public CharacterSheet setExhaustion(UUID characterId, int level, UUID userId) {
		return changeVitalState(characterId, userId, (character, state) -> {
			character.setExhaustion(level);
			return CombatRules.changeExhaustion(state, level, character.getMaxHp());
		});
	}

	@Transactional
	public CharacterSheet addCondition(UUID characterId, Condition condition, UUID userId) {
		return change(characterId, userId, character -> {
			character.addCondition(condition);
			return character;
		});
	}

	@Transactional
	public CharacterSheet removeCondition(UUID characterId, Condition condition, UUID userId) {
		return change(characterId, userId, character -> {
			character.removeCondition(condition);
			return character;
		});
	}

	/** Idempotent: without concentration nothing changes, and the version stays the same. */
	@Transactional
	public CharacterSheet endConcentration(UUID characterId, UUID userId) {
		return change(characterId, userId, character -> {
			character.endConcentration();
			return character;
		});
	}

	// ---------- spells ----------

	/**
	 * Field errors first (400: the request alone and the spell key), then the rules on the state of
	 * the character (422). The effect uses the spellcasting ability of the class; 0 if it has none
	 * at this level, but then it has no spells to cast either.
	 */
	@Transactional
	public SpellCastResult castSpell(UUID characterId, SpellCastRequest request, UUID userId) {
		CharacterEntity character = lockOwned(characterId, userId);
		CastMethod method = CastMethod.valueOf(request.getMethod().name());
		List<InvalidField> errors = new ArrayList<>(
				SpellCastRules.checkRequest(method, request.getSlotLevel(), request.getFeature()));
		Optional<CatalogSpellDetails> found = srdCatalog.spellDetails(request.getSpell());
		if (found.isEmpty()) {
			errors.add(new InvalidField("spell", "is not an SRD spell"));
		}
		if (!errors.isEmpty()) {
			errors.sort(Comparator.comparing(InvalidField::field));
			throw new InvalidCharacterException(errors);
		}
		CatalogSpellDetails spell = found.get();

		// Rage and Wild Shape end at 0 HP: no need to check the vital state first
		CharacterFeatureData featureData = featureDataLoader.load(character);
		SpellFeatureRules.checkCanCast(featureData.featureIds(), character.getActiveEffects());
		CharacterSpellData spellData = spellDataLoader.load(character);
		int level = character.getLevel();
		int castLevel;
		Optional<AbilityKey> castingAbility;
		if (method == CastMethod.FEATURE) {
			// the granted spell need not be among those of the character, nor the class a caster
			SpellCastRules.requireConscious(character.vitalState(), character.getConditions());
			FeatureSpellRules.Cast cast = FeatureSpellRules.cast(request.getFeature(), spell.spell(),
					new FeatureSpellRules.Caster(level, featureData.featureIds(), character.getFeatureChoices(),
							featureData.resources(), character.getResourceUses(),
							SpellSlotRules.pactSlots(character.getCharacterClass(), spellData.table()),
							character.getPactSlotsUsed()));
			cast.resourceUses().forEach(character::setResourceUsed);
			character.setPactSlotsUsed(cast.pactSlotsUsed());
			castLevel = cast.castLevel();
			castingAbility = Optional.of(cast.ability());
		} else {
			SpellCastRules.Cast cast = SpellCastRules.cast(caster(character, spellData), spell, method,
					request.getSlotLevel());
			if (method == CastMethod.MYSTIC_ARCANUM) {
				FeatureSpellRules.spendMysticArcanum(spell.spell().level(), featureData.resources(),
						character.getResourceUses()).forEach(character::setResourceUsed);
			}
			character.setSpellSlotsUsed(cast.slotsUsed());
			character.setPactSlotsUsed(cast.pactSlotsUsed());
			castLevel = cast.castLevel();
			castingAbility = character.getCharacterClass().spellcastingAbility(level);
		}
		int proficiencyBonus = CharacterRules.proficiencyBonus(level);
		int modifier = castingAbility
				.map(ability -> CharacterRules.abilityModifier(character.getAbilityScores().score(ability)))
				.orElse(0);
		SpellCastRules.Effect effect = SpellCastRules.effect(spell, castLevel, level, modifier,
				CharacterRules.spellAttackBonus(proficiencyBonus, modifier),
				CharacterRules.spellSaveDc(proficiencyBonus, modifier));

		// metamagic and Overchannel: their 422 before anything is saved
		Set<String> chosenOptions = character.getFeatureChoices().stream()
				.map(FeatureChoice::option)
				.collect(Collectors.toSet());
		SpellFeatureRules.metamagic(request.getMetamagic() == null ? Set.of() : request.getMetamagic(),
				chosenOptions, spell.spell().level(), castLevel, featureData.resources(), character.getResourceUses())
				.forEach(character::setResourceUsed);
		boolean overchannel = Boolean.TRUE.equals(request.getOverchannel());
		SpellCastRules.Damage selfDamage = null;
		if (overchannel) {
			SpellFeatureRules.Overchannel used = SpellFeatureRules.overchannel(featureData.featureIds(), spell, effect,
					character.getResourceUses());
			character.setResourceUsed(SpellFeatureRules.OVERCHANNEL, used.used());
			selfDamage = used.selfDamage();
		}
		if (spell.concentration()) {
			character.startConcentration(spell.spell().key()); // replaces the previous one
		}
		CharacterSheet sheet = save(character);

		SpellCastRules.Effect withFeatures = SpellFeatureRules.apply(effect, spell,
				new SpellFeatureRules.Caster(featureData.featureIds(), featureData.owner().modifier(),
						PassiveEffects.dragonAncestorDamageType(character.getFeatureChoices())),
				overchannel);
		return new SpellCastResult(sheet, CharacterMapper.toDto(withFeatures), CharacterMapper.toDto(selfDamage));
	}

	/** The spells, slots and state of the character, as the cast rules need them. */
	private static SpellCastRules.Caster caster(CharacterEntity character, CharacterSpellData spellData) {
		CharacterClass characterClass = character.getCharacterClass();
		Set<String> chosenOptions = character.getFeatureChoices().stream()
				.map(FeatureChoice::option)
				.collect(Collectors.toSet());
		Map<String, Boolean> spells = new HashMap<>();
		character.getSpells().forEach(spell -> spells.put(spell.spell(), spell.prepared()));
		SpellRules.alwaysPrepared(character.getSubclass(), character.getLevel(), spellData.subclassSpells(),
				chosenOptions).forEach(spell -> spells.put(spell.key(), true));
		return new SpellCastRules.Caster(characterClass, character.getLevel(), character.vitalState(),
				character.getConditions(), spells, chosenOptions,
				SpellSlotRules.maxSlots(characterClass, spellData.table(), character.getExtraSpellSlots()),
				character.getSpellSlotsUsed(), SpellSlotRules.pactSlots(characterClass, spellData.table()),
				character.getPactSlotsUsed());
	}

	// ---------- custom features and rests ----------

	/** Using the feature (uses + 1) or resetting it by hand. Allowed in any state (a counter). */
	@Transactional
	public CharacterSheet setCustomFeatureUsesSpent(UUID characterId, UUID featureId, int usesSpent, UUID userId) {
		return change(characterId, userId, character -> {
			CustomFeatureEntity feature = character.findCustomFeature(featureId)
					.orElseThrow(CustomFeatureNotFoundException::new);
			int before = feature.getUsesSpent();
			feature.setUsesSpent(usesSpent);
			if (before != usesSpent) {
				character.touch();
			}
			return character;
		});
	}

	/**
	 * Correction by hand of the uses spent (docs/domain.md): 404 if the character does not have the
	 * resource, 422 above its maximum (counters have none).
	 */
	@Transactional
	public CharacterSheet setResourceUsesSpent(UUID characterId, String resourceKey, int usesSpent, UUID userId) {
		return change(characterId, userId, character -> {
			ResourceDefinition resource = featureDataLoader.load(character).resource(resourceKey)
					.orElseThrow(() -> new ResourceNotFoundException(resourceKey));
			if (!resource.isCounter() && usesSpent > resource.max()) {
				throw new RuleViolationException("%s has %d uses: %d spent is too many"
						.formatted(resource.name(), resource.max(), usesSpent));
			}
			character.setResourceUsed(resourceKey, usesSpent);
			return character;
		});
	}

	/**
	 * Uses an automated feature (docs/domain.md, "Privilegi automatizzati"): 404 if the character
	 * does not have it, 400 for the fields, 422 for the rules (FeatureUseRules).
	 */
	@Transactional
	public FeatureUseResult useFeature(UUID characterId, FeatureUseRequest request, UUID userId) {
		CharacterEntity character = lockOwned(characterId, userId);
		CharacterFeatureData featureData = featureDataLoader.load(character);
		FeatureDefinition definition = FeatureRules.owned(featureData.owner(), featureData.classFeatures(),
						featureData.traits(), request.getFeature())
				.orElseThrow(() -> new FeatureNotFoundException(request.getFeature()));
		FeatureUseRules.Request useRequest = new FeatureUseRules.Request(request.getFeature(), request.getRoll(),
				request.getSlotLevel(), request.getAmount(), request.getSelf(), request.getUndeadOrFiend(),
				request.getFrenzy());
		List<InvalidField> errors = new ArrayList<>(
				FeatureUseRules.checkRequest(definition, featureData.owner().subclass(), useRequest));
		if (!errors.isEmpty()) {
			errors.sort(Comparator.comparing(InvalidField::field));
			throw new InvalidCharacterException(errors);
		}
		CharacterSpellData spellData = spellDataLoader.load(character);
		FeatureUseRules.Outcome outcome = FeatureUseRules.use(definition, new FeatureUseRules.User(
				featureData.owner(), character.vitalState(), character.getConditions(), effectiveMaxHp(character),
				featureData.resources(), character.getResourceUses(), character.getActiveEffects(),
				SpellSlotRules.maxSlots(character.getCharacterClass(), spellData.table(), character.getExtraSpellSlots()),
				character.getSpellSlotsUsed()), useRequest);
		outcome.resourceUses().forEach(character::setResourceUsed);
		character.setSpellSlotsUsed(outcome.slotsUsed());
		if (outcome.createdSlotLevel() != null) {
			List<Integer> extra = new ArrayList<>(character.getExtraSpellSlots());
			extra.set(outcome.createdSlotLevel() - 1, extra.get(outcome.createdSlotLevel() - 1) + 1);
			character.setExtraSpellSlots(extra);
		}
		if (outcome.pactSlotsRecovered()) {
			character.setPactSlotsUsed(0);
		}
		outcome.startedEffects().forEach(character::startEffect);
		outcome.removedConditions().forEach(character::removeCondition);
		character.applyVitalState(outcome.state());
		if (outcome.endsConcentration()) {
			character.endConcentration();
		}
		return new FeatureUseResult(save(character), CharacterMapper.toDto(outcome.effect()));
	}

	/** Idempotent: an effect not active changes nothing. Rage ends Frenzy too, with its exhaustion. */
	@Transactional
	public CharacterSheet endActiveEffect(UUID characterId, String effectKey, UUID userId) {
		return change(characterId, userId, character -> {
			endEffects(character, FeatureCombatRules.endedWith(effectKey, character.getActiveEffects()));
			return character;
		});
	}

	@Transactional
	public CharacterSheet shortRest(UUID characterId, ShortRestRequest request, UUID userId) {
		return change(characterId, userId, character -> {
			List<FeatureRestRules.SlotRecovery> slots = request.getSlotRecovery() == null ? List.of()
					: request.getSlotRecovery().stream()
							.map(slot -> new FeatureRestRules.SlotRecovery(slot.getLevel(), slot.getCount()))
							.toList();
			List<InvalidField> errors = new ArrayList<>(
					RestRules.checkHitDiceRolls(request.getHitDiceRolls(), character.getCharacterClass().hitDie()));
			errors.addAll(FeatureRestRules.checkRequest(request.getHitDiceRolls(), request.getSongOfRestRoll(), slots));
			if (!errors.isEmpty()) {
				errors.sort(Comparator.comparing(InvalidField::field));
				throw new InvalidCharacterException(errors);
			}
			// every rule first (422), then the changes
			CharacterFeatureData featureData = featureDataLoader.load(character);
			RestRules.ShortRestOutcome outcome = RestRules.shortRest(character.vitalState(),
					character.getHitDiceSpent(), character.getLevel(), request.getHitDiceRolls(),
					CharacterRules.abilityModifier(character.getAbilityScores().score(AbilityKey.CON)),
					effectiveMaxHp(character));
			Optional<FeatureRestRules.Recovery> recovery = FeatureRestRules.recoverSlots(slots, character.getLevel(),
					featureData.resources(), character.getResourceUses(), character.getSpellSlotsUsed());
			String resilience = fiendishResilience(request.getFiendishResilience(), featureData);

			VitalState state = outcome.state();
			if (request.getSongOfRestRoll() != null) { // at least one hit die spent (checkRequest)
				state = CombatRules.heal(state, request.getSongOfRestRoll(), effectiveMaxHp(character));
			}
			character.applyVitalState(state);
			character.setHitDiceSpent(outcome.hitDiceSpent());
			character.setPactSlotsUsed(0);
			Set<String> shortRest = featureData.resources().stream()
					.filter(resource -> resource.recharge() == Recharge.SHORT_REST)
					.map(ResourceDefinition::key)
					.collect(Collectors.toSet());
			character.rechargeResources(shortRest::contains);
			FeatureRestRules.sorcerousRestoration(featureData.featureIds(), character.getResourceUses())
					.ifPresent(used -> character.setResourceUsed(FeatureRestRules.SORCERY_POINTS, used));
			recovery.ifPresent(slotRecovery -> {
				character.setSpellSlotsUsed(slotRecovery.slotsUsed());
				character.setResourceUsed(slotRecovery.resource(), slotRecovery.used());
			});
			chooseFiendishResilience(character, resilience);
			if (character.rechargeCustomFeatures(EnumSet.of(Recharge.SHORT_REST))) {
				character.touch();
			}
			return character;
		});
	}

	/**
	 * A long rest without choices: the same as a request with no body. Transactional on its own: a
	 * call inside the class does not go through the Spring proxy.
	 */
	@Transactional
	public CharacterSheet longRest(UUID characterId, UUID userId) {
		return longRest(characterId, null, userId);
	}

	@Transactional
	public CharacterSheet longRest(UUID characterId, LongRestRequest request, UUID userId) {
		return change(characterId, userId, character -> {
			RestRules.requireLongRest(character.vitalState());
			String resilience = fiendishResilience(request == null ? null : request.getFiendishResilience(),
					featureDataLoader.load(character));
			// Frenzy: the + 1 of the end of Rage comes before the - 1 of the rest, and can kill
			endEffects(character, FeatureCombatRules.endedByLongRest(character.getActiveEffects()));
			if (character.isDead()) {
				return character;
			}
			RestRules.LongRestOutcome outcome = RestRules.longRest(character.vitalState(),
					character.getHitDiceSpent(), character.getLevel(), character.getExhaustion(), character.getMaxHp());
			character.applyVitalState(outcome.state());
			character.setHitDiceSpent(outcome.hitDiceSpent());
			character.setExhaustion(outcome.exhaustion());
			character.setSpellSlotsUsed(SpellSlotRules.none());
			character.setExtraSpellSlots(SpellSlotRules.none());
			character.setPactSlotsUsed(0);
			character.endConcentration();
			character.rechargeResources(key -> true);
			chooseFiendishResilience(character, resilience);
			if (character.rechargeCustomFeatures(EnumSet.of(Recharge.SHORT_REST, Recharge.LONG_REST))) {
				character.touch();
			}
			return character;
		});
	}

	// ---------- helpers ----------

	@FunctionalInterface
	private interface VitalStateChange {
		VitalState apply(CharacterEntity character, VitalState state);
	}

	private CharacterSheet changeVitalState(UUID characterId, UUID userId, VitalStateChange change) {
		return change(characterId, userId, character -> {
			character.applyVitalState(change.apply(character, character.vitalState()));
			return character;
		});
	}

	private CharacterSheet change(UUID characterId, UUID userId, UnaryOperator<CharacterEntity> change) {
		return save(change.apply(lockOwned(characterId, userId)));
	}

	/**
	 * Read access is checked before taking the lock, so users who cannot see the character
	 * never wait on it; the 403 goes only to users who can already read it.
	 */
	private CharacterEntity lockOwned(UUID characterId, UUID userId) {
		if (!characterRepository.isReadableBy(characterId, userId)) {
			throw new CharacterNotFoundException();
		}
		CharacterEntity character = characterRepository.findByIdForUpdate(characterId)
				.orElseThrow(CharacterNotFoundException::new); // deleted in the meantime
		if (!character.getOwnerId().equals(userId)) {
			throw new AccessDeniedException("Only the owner can change a character");
		}
		return character;
	}

	/**
	 * Ends the concentration if the action has broken it, then flushes now so the sheet shows the
	 * new version and updatedAt. No optimistic lock failure is possible here: we hold the row lock,
	 * so nobody else has changed the row since we read it.
	 */
	private CharacterSheet save(CharacterEntity character) {
		// Frenzy can kill: then the effects that end at death end too
		Set<String> ended = FeatureCombatRules.endedBy(character.vitalState(), character.getActiveEffects());
		while (!ended.isEmpty()) {
			endEffects(character, ended);
			ended = FeatureCombatRules.endedBy(character.vitalState(), character.getActiveEffects());
		}
		if (CombatRules.endsConcentration(character.vitalState(), character.getConditions())) {
			character.endConcentration();
		}
		CharacterEntity saved = characterRepository.saveAndFlush(character);
		return CharacterMapper.toSheet(saved, spellDataLoader.load(saved), featureDataLoader.load(saved));
	}

	/** The Fiendish Resilience effect chosen in a rest; null if none is chosen. 422 without the feature. */
	private static String fiendishResilience(it.lorenzoscarpa.dnd.api.model.DamageType type,
			CharacterFeatureData featureData) {
		return type == null ? null
				: FeatureRestRules.fiendishResilience(DamageType.valueOf(type.name()), featureData.featureIds());
	}

	/** Replaces the Fiendish Resilience effect with the chosen one; nothing if none is chosen. */
	private static void chooseFiendishResilience(CharacterEntity character, String effect) {
		if (effect != null) {
			FeatureRestRules.fiendishResilienceEffects(character.getActiveEffects()).forEach(character::endEffect);
			character.startEffect(effect);
		}
	}

	/** Ends the effects; with Rage and Frenzy, one more level of exhaustion (at 6 the character dies). */
	private static void endEffects(CharacterEntity character, Set<String> ended) {
		boolean exhausts = FeatureCombatRules.exhausts(ended, character.getActiveEffects());
		ended.forEach(character::endEffect);
		if (exhausts) {
			int exhaustion = FeatureCombatRules.oneMoreExhaustion(character.getExhaustion());
			character.setExhaustion(exhaustion);
			character.applyVitalState(
					CombatRules.changeExhaustion(character.vitalState(), exhaustion, character.getMaxHp()));
		}
	}

	private static int effectiveMaxHp(CharacterEntity character) {
		return CharacterRules.effectiveMaxHp(character.getMaxHp(), character.getExhaustion());
	}
}
