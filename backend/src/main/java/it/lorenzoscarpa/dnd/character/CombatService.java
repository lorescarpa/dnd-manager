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
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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

	/** Prefix of the Fiendish Resilience effects, the only ones a long rest does not end. */
	static final String FIENDISH_RESILIENCE = "FIENDISH_RESILIENCE_";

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
		List<InvalidField> unavailable = new ArrayList<>();
		if (request.getRelentlessRageSave() != null) {
			unavailable.add(notAvailableYet("relentlessRageSave"));
		}
		if (Boolean.TRUE.equals(request.getUseRelentlessEndurance())) {
			// Its availability is a resource used, saved from the automated features phase on.
			unavailable.add(new InvalidField("useRelentlessEndurance",
					"automated features are not available yet: must be false"));
		}
		if (!unavailable.isEmpty()) {
			throw new InvalidCharacterException(unavailable);
		}
		CombatRules.DamageOutcome outcome = CombatRules.takeDamage(character.vitalState(), request.getAmount(),
				DamageType.valueOf(request.getDamageType().name()), Boolean.TRUE.equals(request.getCritical()),
				PassiveEffects.defenses(featureDataLoader.load(character).passiveOwner(character)),
				effectiveMaxHp(character));
		character.applyVitalState(outcome.state());
		CharacterSheet sheet = save(character); // ends the concentration at 0 HP or dead
		int damage = outcome.damageAfterDefenses();
		return new DamageResult()
				.character(sheet)
				.damageAfterDefenses(damage)
				.temporaryHpLost(outcome.temporaryHpLost())
				.hpLost(outcome.hpLost())
				.concentrationCheckDc(sheet.getConcentration() != null && damage > 0
						? CombatRules.concentrationCheckDc(damage)
						: null)
				.relentlessEnduranceUsed(false)
				.relentlessRageUsed(false);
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

	/** A request field of the automated features (docs/api.yaml), accepted from that phase on. */
	private static InvalidField notAvailableYet(String field) {
		return new InvalidField(field, "is not available yet: it comes with the automated features; must be absent");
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
		List<InvalidField> errors = new ArrayList<>(SpellCastRules.checkRequest(method, request.getSlotLevel()));
		if (request.getFeature() != null) {
			errors.add(notAvailableYet("feature"));
		}
		if (request.getMetamagic() != null && !request.getMetamagic().isEmpty()) {
			errors.add(notAvailableYet("metamagic"));
		}
		if (Boolean.TRUE.equals(request.getOverchannel())) {
			errors.add(notAvailableYet("overchannel"));
		}
		Optional<CatalogSpellDetails> found = srdCatalog.spellDetails(request.getSpell());
		if (found.isEmpty()) {
			errors.add(new InvalidField("spell", "is not an SRD spell"));
		}
		if (!errors.isEmpty()) {
			errors.sort(Comparator.comparing(InvalidField::field));
			throw new InvalidCharacterException(errors);
		}
		CatalogSpellDetails spell = found.get();

		SpellCastRules.Cast cast = SpellCastRules.cast(caster(character), spell, method, request.getSlotLevel());
		character.setSpellSlotsUsed(cast.slotsUsed());
		character.setPactSlotsUsed(cast.pactSlotsUsed());
		if (spell.concentration()) {
			character.startConcentration(spell.spell().key()); // replaces the previous one
		}
		CharacterSheet sheet = save(character);

		int level = character.getLevel();
		int proficiencyBonus = CharacterRules.proficiencyBonus(level);
		int modifier = character.getCharacterClass().spellcastingAbility(level)
				.map(ability -> CharacterRules.abilityModifier(character.getAbilityScores().score(ability)))
				.orElse(0);
		SpellCastRules.Effect effect = SpellCastRules.effect(spell, cast.castLevel(), level, modifier,
				CharacterRules.spellAttackBonus(proficiencyBonus, modifier),
				CharacterRules.spellSaveDc(proficiencyBonus, modifier));
		return new SpellCastResult(sheet, CharacterMapper.toDto(effect), null); // no Overchannel yet
	}

	/** The spells, slots and state of the character, as the cast rules need them. */
	private SpellCastRules.Caster caster(CharacterEntity character) {
		CharacterClass characterClass = character.getCharacterClass();
		CharacterSpellData spellData = spellDataLoader.load(character);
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
		if (!FeatureUseRules.supported(definition)) {
			// until the features of the races are implemented (step 5c)
			throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
					request.getFeature() + " cannot be used yet");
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

	/** Idempotent: an effect not active changes nothing. */
	@Transactional
	public CharacterSheet endActiveEffect(UUID characterId, String effectKey, UUID userId) {
		return change(characterId, userId, character -> {
			character.endEffect(effectKey);
			return character;
		});
	}

	@Transactional
	public CharacterSheet shortRest(UUID characterId, ShortRestRequest request, UUID userId) {
		return change(characterId, userId, character -> {
			List<InvalidField> errors = new ArrayList<>(
					RestRules.checkHitDiceRolls(request.getHitDiceRolls(), character.getCharacterClass().hitDie()));
			if (request.getSlotRecovery() != null && !request.getSlotRecovery().isEmpty()) {
				// Once per long rest: the use is tracked from the automated features on (docs/decisions.md).
				errors.add(new InvalidField("slotRecovery",
						"is not available yet: its use comes with the automated features; must be empty"));
			}
			if (request.getSongOfRestRoll() != null) {
				errors.add(notAvailableYet("songOfRestRoll"));
			}
			if (request.getFiendishResilience() != null) {
				errors.add(notAvailableYet("fiendishResilience"));
			}
			if (!errors.isEmpty()) {
				errors.sort(Comparator.comparing(InvalidField::field));
				throw new InvalidCharacterException(errors);
			}
			RestRules.ShortRestOutcome outcome = RestRules.shortRest(character.vitalState(),
					character.getHitDiceSpent(), character.getLevel(), request.getHitDiceRolls(),
					CharacterRules.abilityModifier(character.getAbilityScores().score(AbilityKey.CON)),
					effectiveMaxHp(character));
			character.applyVitalState(outcome.state());
			character.setHitDiceSpent(outcome.hitDiceSpent());
			character.setPactSlotsUsed(0);
			Set<String> shortRest = featureDataLoader.load(character).resources().stream()
					.filter(resource -> resource.recharge() == Recharge.SHORT_REST)
					.map(ResourceDefinition::key)
					.collect(Collectors.toSet());
			character.rechargeResources(shortRest::contains);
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
			if (request != null && request.getFiendishResilience() != null) {
				throw new InvalidCharacterException(List.of(notAvailableYet("fiendishResilience")));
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
			character.endEffectsExcept(key -> key.startsWith(FIENDISH_RESILIENCE));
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
		if (CombatRules.endsConcentration(character.vitalState(), character.getConditions())) {
			character.endConcentration();
		}
		CharacterEntity saved = characterRepository.saveAndFlush(character);
		return CharacterMapper.toSheet(saved, spellDataLoader.load(saved), featureDataLoader.load(saved));
	}

	private static int effectiveMaxHp(CharacterEntity character) {
		return CharacterRules.effectiveMaxHp(character.getMaxHp(), character.getExhaustion());
	}
}
