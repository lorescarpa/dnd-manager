package it.lorenzoscarpa.dnd.character;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The features that act inside the other combat actions (docs/domain.md, "Danni e punti ferita" and
 * the barbarian): Relentless Rage and Relentless Endurance when the damage drops the character to
 * 0 HP, the effects that end at 0 HP and at death, the exhaustion of Frenzy. Pure: it reads the
 * state and returns the changes, the service saves them.
 */
final class FeatureCombatRules {

	static final String RELENTLESS_RAGE = "RELENTLESS_RAGE";
	static final String RELENTLESS_ENDURANCE = "RELENTLESS_ENDURANCE";
	/** The highest exhaustion level: the character dies. */
	static final int MAX_EXHAUSTION = 6;

	/** Rage, Wild Shape and Sacred Weapon end at 0 HP (and so at death). */
	private static final Set<String> END_AT_0_HP = Set.of(FeatureDefinitions.RAGE, FeatureDefinitions.WILD_SHAPE,
			FeatureDefinitions.SACRED_WEAPON);
	/** Empty Body ends at death, not at 0 HP. */
	private static final Set<String> END_AT_DEATH = Set.of(FeatureDefinitions.RAGE, FeatureDefinitions.WILD_SHAPE,
			FeatureDefinitions.SACRED_WEAPON, FeatureDefinitions.EMPTY_BODY);

	private FeatureCombatRules() {
	}

	// ---------- damage ----------

	/**
	 * The choices sent with the damage.
	 *
	 * @param relentlessRageSave     total of the CON save of Relentless Rage; null if not sent
	 * @param useRelentlessEndurance use Relentless Endurance if it is needed and available
	 */
	record Survival(Integer relentlessRageSave, boolean useRelentlessEndurance) {
	}

	/**
	 * The state after the damage and the features used to stay at 1 HP.
	 *
	 * @param resourceUses the new uses of the resources that changed
	 */
	record DamageOutcome(VitalState state, Map<String, Integer> resourceUses, boolean relentlessRageUsed,
			boolean relentlessEnduranceUsed) {
	}

	/**
	 * The choices first, whatever the damage: a feature the character does not have is a 422.
	 *
	 * @param featureIds the features of the character ({@link FeatureRules#ids})
	 */
	static void checkSurvival(Survival survival, Set<String> featureIds) {
		if (survival.relentlessRageSave() != null && !featureIds.contains("relentless-rage")) {
			throw new RuleViolationException("The character has no relentless-rage");
		}
		if (survival.useRelentlessEndurance() && !featureIds.contains("relentless-endurance")) {
			throw new RuleViolationException("The character has no relentless-endurance");
		}
	}

	/**
	 * After the damage: if it dropped the character from above 0 HP to 0 without killing it,
	 * Relentless Rage first (with Rage active: the counter grows anyway, a total at least equal to
	 * the DC leaves 1 HP), then Relentless Endurance if the save failed and a use is left. Choices
	 * that are not needed change nothing (docs/decisions.md).
	 *
	 * @param before the state before the damage
	 * @param after  the state after the damage ({@link CombatRules#takeDamage})
	 */
	static DamageOutcome survive(VitalState before, VitalState after, Survival survival, Set<String> activeEffects,
			List<ResourceDefinition> resources, Map<String, Integer> resourceUses) {
		Map<String, Integer> uses = new HashMap<>();
		boolean dropped = before.currentHp() > 0 && after.currentHp() == 0 && !after.dead();
		if (!dropped) {
			return new DamageOutcome(after, uses, false, false);
		}
		if (survival.relentlessRageSave() != null && activeEffects.contains(FeatureDefinitions.RAGE)) {
			int used = resourceUses.getOrDefault(RELENTLESS_RAGE, 0);
			uses.put(RELENTLESS_RAGE, used + 1);
			if (survival.relentlessRageSave() >= FeatureRules.relentlessRageDc(used)) {
				return new DamageOutcome(after.withCurrentHp(1), uses, true, false);
			}
		}
		if (survival.useRelentlessEndurance()) {
			int used = resourceUses.getOrDefault(RELENTLESS_ENDURANCE, 0);
			boolean available = resources.stream()
					.anyMatch(resource -> resource.key().equals(RELENTLESS_ENDURANCE)
							&& (resource.max() == null || used < resource.max()));
			if (available) {
				uses.put(RELENTLESS_ENDURANCE, used + 1);
				return new DamageOutcome(after.withCurrentHp(1), uses, false, true);
			}
		}
		return new DamageOutcome(after, uses, false, false);
	}

	// ---------- end of the effects ----------

	/**
	 * The active effects that the vital state ends: Rage, Wild Shape and Sacred Weapon at 0 HP,
	 * also Empty Body at death; Frenzy with Rage.
	 */
	static Set<String> endedBy(VitalState state, Set<String> activeEffects) {
		Set<String> ending = state.dead() ? END_AT_DEATH : state.currentHp() == 0 ? END_AT_0_HP : Set.of();
		Set<String> ended = new HashSet<>();
		activeEffects.stream().filter(ending::contains).forEach(ended::add);
		return withFrenzy(ended, activeEffects);
	}

	/**
	 * The effects that end when the user ends one: with Rage also Frenzy. Frenzy alone is a manual
	 * correction and leaves Rage active. Empty if the effect is not active.
	 */
	static Set<String> endedWith(String effect, Set<String> activeEffects) {
		return activeEffects.contains(effect) ? withFrenzy(Set.of(effect), activeEffects) : Set.of();
	}

	/** The long rest ends every effect but Fiendish Resilience: Rage included, with its exhaustion. */
	static Set<String> endedByLongRest(Set<String> activeEffects) {
		Set<String> ended = new HashSet<>();
		activeEffects.stream()
				.filter(effect -> !effect.startsWith(PassiveEffects.FIENDISH_RESILIENCE))
				.forEach(ended::add);
		return Set.copyOf(ended);
	}

	/** The exhaustion after one more level, as for Frenzy: at most 6, where the character dies. */
	static int oneMoreExhaustion(int exhaustion) {
		return Math.min(MAX_EXHAUSTION, exhaustion + 1);
	}

	/** Frenzy: one level of exhaustion when Rage ends with Frenzy active. */
	static boolean exhausts(Set<String> ended, Set<String> activeEffects) {
		return ended.contains(FeatureDefinitions.RAGE) && activeEffects.contains(FeatureDefinitions.FRENZY);
	}

	private static Set<String> withFrenzy(Set<String> ended, Set<String> activeEffects) {
		Set<String> result = new HashSet<>(ended);
		if (ended.contains(FeatureDefinitions.RAGE) && activeEffects.contains(FeatureDefinitions.FRENZY)) {
			result.add(FeatureDefinitions.FRENZY);
		}
		return Set.copyOf(result);
	}
}
