package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.DamageRequest;
import it.lorenzoscarpa.dnd.api.model.DamageResult;
import it.lorenzoscarpa.dnd.api.model.ShortRestRequest;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;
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
 * <p>Concentration: no character can concentrate until the spell catalog exists, so ending it
 * (on damage, on incapacitating conditions, on request) has nothing to do yet.
 */
@Service
public class CombatService {

	private final CharacterRepository characterRepository;
	private final CharacterSpellDataLoader spellDataLoader;

	CombatService(CharacterRepository characterRepository, CharacterSpellDataLoader spellDataLoader) {
		this.characterRepository = characterRepository;
		this.spellDataLoader = spellDataLoader;
	}

	@Transactional
	public DamageResult takeDamage(UUID characterId, DamageRequest request, UUID userId) {
		CharacterEntity character = lockOwned(characterId, userId);
		if (Boolean.TRUE.equals(request.getUseRelentlessEndurance())) {
			// Its availability is a resource used, saved from the automated features phase on.
			throw new InvalidCharacterException(List.of(new InvalidField("useRelentlessEndurance",
					"automated features are not available yet: must be false")));
		}
		CombatRules.DamageOutcome outcome = CombatRules.takeDamage(character.vitalState(), request.getAmount(),
				DamageType.valueOf(request.getDamageType().name()), Boolean.TRUE.equals(request.getCritical()),
				DamageDefenses.racial(character.getRace(), character.getDraconicAncestry()),
				effectiveMaxHp(character));
		character.applyVitalState(outcome.state());
		return new DamageResult()
				.character(save(character))
				.damageAfterDefenses(outcome.damageAfterDefenses())
				.temporaryHpLost(outcome.temporaryHpLost())
				.hpLost(outcome.hpLost())
				.concentrationCheckDc(null)
				.relentlessEnduranceUsed(false);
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

	/** Idempotent; nothing to end yet (see the class comment), so only the permissions are checked. */
	@Transactional
	public CharacterSheet endConcentration(UUID characterId, UUID userId) {
		return change(characterId, userId, UnaryOperator.identity());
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

	@Transactional
	public CharacterSheet shortRest(UUID characterId, ShortRestRequest request, UUID userId) {
		return change(characterId, userId, character -> {
			List<InvalidField> errors = new ArrayList<>(
					RestRules.checkHitDiceRolls(request.getHitDiceRolls(), character.getCharacterClass().hitDie()));
			if (request.getSlotRecovery() != null && !request.getSlotRecovery().isEmpty()) {
				errors.add(new InvalidField("slotRecovery", "spell slots are not available yet: must be empty"));
			}
			if (!errors.isEmpty()) {
				throw new InvalidCharacterException(errors);
			}
			RestRules.ShortRestOutcome outcome = RestRules.shortRest(character.vitalState(),
					character.getHitDiceSpent(), character.getLevel(), request.getHitDiceRolls(),
					CharacterRules.abilityModifier(character.getAbilityScores().score(AbilityKey.CON)),
					effectiveMaxHp(character));
			character.applyVitalState(outcome.state());
			character.setHitDiceSpent(outcome.hitDiceSpent());
			if (character.rechargeCustomFeatures(EnumSet.of(Recharge.SHORT_REST))) {
				character.touch();
			}
			return character;
		});
	}

	@Transactional
	public CharacterSheet longRest(UUID characterId, UUID userId) {
		return change(characterId, userId, character -> {
			RestRules.LongRestOutcome outcome = RestRules.longRest(character.vitalState(),
					character.getHitDiceSpent(), character.getLevel(), character.getExhaustion(), character.getMaxHp());
			character.applyVitalState(outcome.state());
			character.setHitDiceSpent(outcome.hitDiceSpent());
			character.setExhaustion(outcome.exhaustion());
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
	 * Flushes now so the sheet shows the new version and updatedAt. No optimistic lock failure is
	 * possible here: we hold the row lock, so nobody else has changed the row since we read it.
	 */
	private CharacterSheet save(CharacterEntity character) {
		CharacterEntity saved = characterRepository.saveAndFlush(character);
		return CharacterMapper.toSheet(saved, spellDataLoader.load(saved));
	}

	private static int effectiveMaxHp(CharacterEntity character) {
		return CharacterRules.effectiveMaxHp(character.getMaxHp(), character.getExhaustion());
	}
}
