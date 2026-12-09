package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.character.FeatureRestRules.Recovery;
import it.lorenzoscarpa.dnd.character.FeatureRestRules.SlotRecovery;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FeatureRestRulesTest {

	private static final List<ResourceDefinition> WIZARD = List.of(
			new ResourceDefinition("ARCANE_RECOVERY", "Arcane Recovery", 1, Recharge.LONG_REST));
	private static final List<ResourceDefinition> DRUID = List.of(
			new ResourceDefinition("WILD_SHAPE", "Wild Shape", 2, Recharge.SHORT_REST),
			new ResourceDefinition("NATURAL_RECOVERY", "Natural Recovery", 1, Recharge.LONG_REST));
	/** 4 of 1st level, 3 of 2nd, 2 of 3rd used. */
	private static final List<Integer> USED = List.of(4, 3, 2, 0, 0, 0, 0, 0, 0);

	// ---------- the request ----------

	@Test
	void songOfRestNeedsAHitDie() {
		assertThat(FeatureRestRules.checkRequest(List.of(), 4, List.of()))
				.containsExactly(new InvalidField("songOfRestRoll", "requires at least one hit die spent"));
		assertThat(FeatureRestRules.checkRequest(List.of(3), 4, List.of())).isEmpty();
		assertThat(FeatureRestRules.checkRequest(List.of(), null, List.of())).isEmpty();
	}

	@Test
	void everyLevelOnce() {
		assertThat(FeatureRestRules.checkRequest(List.of(), null,
				List.of(new SlotRecovery(1, 1), new SlotRecovery(2, 1), new SlotRecovery(1, 1), new SlotRecovery(1, 1))))
				.containsExactly(new InvalidField("slotRecovery", "has level 1 more than once"));
	}

	// ---------- Arcane Recovery and Natural Recovery ----------

	@Test
	void arcaneRecoveryFreesTheSlotsAndSpendsTheUse() {
		// 6th level: 3 levels of slots
		Optional<Recovery> recovery = FeatureRestRules.recoverSlots(
				List.of(new SlotRecovery(1, 1), new SlotRecovery(2, 1)), 6, WIZARD, Map.of(), USED);

		assertThat(recovery).contains(new Recovery("ARCANE_RECOVERY", 1, List.of(3, 2, 2, 0, 0, 0, 0, 0, 0)));
	}

	@Test
	void naturalRecoveryForTheDruidOfTheLand() {
		assertThat(FeatureRestRules.recoverSlots(List.of(new SlotRecovery(3, 1)), 5, DRUID, Map.of(), USED))
				.contains(new Recovery("NATURAL_RECOVERY", 1, List.of(4, 3, 1, 0, 0, 0, 0, 0, 0)));
	}

	@Test
	void nothingToRecoverSpendsNothing() {
		assertThat(FeatureRestRules.recoverSlots(List.of(), 6, List.of(), Map.of(), USED)).isEmpty();
	}

	@ParameterizedTest(name = "level {0}: at most {1}")
	@CsvSource({ "1, 1", "2, 1", "5, 3", "20, 10" })
	void atMostHalfTheLevelRoundedUp(int level, int limit) {
		List<Integer> allUsed = List.of(20, 9, 9, 9, 9, 0, 0, 0, 0);
		assertThat(FeatureRestRules.recoverSlots(List.of(new SlotRecovery(1, limit)), level, WIZARD, Map.of(),
				allUsed)).isPresent();
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureRestRules.recoverSlots(List.of(new SlotRecovery(1, limit + 1)), level, WIZARD,
						Map.of(), allUsed))
				.withMessage("The recovered slots add up to %d levels: at most %d at level %d", limit + 1, limit, level);
	}

	@Test
	void onlyTheSlotsSpent() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureRestRules.recoverSlots(List.of(new SlotRecovery(4, 1)), 9, WIZARD, Map.of(), USED))
				.withMessage("Only 0 spell slots of level 4 are used: 1 cannot be recovered");
	}

	@Test
	void oncePerLongRest() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureRestRules.recoverSlots(List.of(new SlotRecovery(1, 1)), 6, WIZARD,
						Map.of("ARCANE_RECOVERY", 1), USED))
				.withMessage("No ARCANE_RECOVERY left: 1 of 1 used");
	}

	@Test
	void slotRecoveryNeedsTheFeature() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureRestRules.recoverSlots(List.of(new SlotRecovery(1, 1)), 6, List.of(), Map.of(),
						USED))
				.withMessage("The character has no arcane-recovery or natural-recovery: it cannot recover spell slots");
	}

	// ---------- Sorcerous Restoration ----------

	@ParameterizedTest(name = "{0} used: {1} after the rest")
	@CsvSource({ "10, 6", "4, 0", "2, 0", "0, 0" })
	void sorcerousRestorationGivesBackFourPoints(int used, int expected) {
		assertThat(FeatureRestRules.sorcerousRestoration(Set.of("sorcerous-restoration"),
				Map.of("SORCERY_POINTS", used))).contains(expected);
	}

	@Test
	void noRestorationWithoutTheFeature() {
		assertThat(FeatureRestRules.sorcerousRestoration(Set.of(), Map.of("SORCERY_POINTS", 10))).isEmpty();
	}

	// ---------- Fiendish Resilience ----------

	@Test
	void fiendishResilienceNeedsTheFeature() {
		assertThat(FeatureRestRules.fiendishResilience(DamageType.FIRE, Set.of("fiendish-resilience")))
				.isEqualTo("FIENDISH_RESILIENCE_FIRE");
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureRestRules.fiendishResilience(DamageType.FIRE, Set.of()))
				.withMessage("The character has no fiendish-resilience");
	}

	@Test
	void theFiendishResilienceEffectsToReplace() {
		assertThat(FeatureRestRules.fiendishResilienceEffects(Set.of("RAGE", "FIENDISH_RESILIENCE_COLD")))
				.containsExactly("FIENDISH_RESILIENCE_COLD");
	}
}
