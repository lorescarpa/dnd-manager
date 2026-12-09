package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FeatureCombatRulesTest {

	private static final VitalState AT_10 = new VitalState(10, 0, 0, 0, false);
	private static final VitalState AT_0 = new VitalState(0, 0, 0, 0, false);
	private static final List<ResourceDefinition> RESOURCES = List.of(
			new ResourceDefinition("RELENTLESS_RAGE", "Relentless Rage", null, Recharge.SHORT_REST),
			new ResourceDefinition("RELENTLESS_ENDURANCE", "Relentless Endurance", 1, Recharge.LONG_REST));
	private static final Set<String> RAGING = Set.of("RAGE");

	// ---------- choices ----------

	@Test
	void theChoicesNeedTheFeature() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureCombatRules.checkSurvival(new FeatureCombatRules.Survival(15, false), Set.of()))
				.withMessage("The character has no relentless-rage");
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureCombatRules.checkSurvival(new FeatureCombatRules.Survival(null, true),
						Set.of("relentless-rage")))
				.withMessage("The character has no relentless-endurance");
		assertThatNoException().isThrownBy(() -> FeatureCombatRules.checkSurvival(
				new FeatureCombatRules.Survival(15, true), Set.of("relentless-rage", "relentless-endurance")));
		assertThatNoException().isThrownBy(() -> FeatureCombatRules.checkSurvival(
				new FeatureCombatRules.Survival(null, false), Set.of()));
	}

	// ---------- Relentless Rage ----------

	@ParameterizedTest(name = "uses {0}, save {1}: 1 HP {2}")
	@CsvSource({
			"0, 10, true", // DC 10
			"0, 9, false",
			"2, 20, true", // DC 20
			"2, 19, false" })
	void relentlessRageNeedsTheDcAndCountsTheUseAnyway(int uses, int save, boolean survives) {
		FeatureCombatRules.DamageOutcome outcome = survive(AT_10, AT_0, new FeatureCombatRules.Survival(save, false),
				RAGING, Map.of("RELENTLESS_RAGE", uses));

		assertThat(outcome.state().currentHp()).isEqualTo(survives ? 1 : 0);
		assertThat(outcome.relentlessRageUsed()).isEqualTo(survives);
		assertThat(outcome.resourceUses()).isEqualTo(Map.of("RELENTLESS_RAGE", uses + 1));
	}

	@Test
	void relentlessRageNeedsRage() {
		FeatureCombatRules.DamageOutcome outcome = survive(AT_10, AT_0, new FeatureCombatRules.Survival(30, false),
				Set.of(), Map.of());

		assertThat(outcome).isEqualTo(new FeatureCombatRules.DamageOutcome(AT_0, Map.of(), false, false));
	}

	// ---------- Relentless Endurance ----------

	@Test
	void relentlessEnduranceLeavesOneHpAndSpendsTheUse() {
		FeatureCombatRules.DamageOutcome outcome = survive(AT_10, AT_0, new FeatureCombatRules.Survival(null, true),
				Set.of(), Map.of());

		assertThat(outcome.state()).isEqualTo(new VitalState(1, 0, 0, 0, false));
		assertThat(outcome.relentlessEnduranceUsed()).isTrue();
		assertThat(outcome.resourceUses()).isEqualTo(Map.of("RELENTLESS_ENDURANCE", 1));
	}

	@Test
	void relentlessEnduranceAlreadyUsedChangesNothing() {
		FeatureCombatRules.DamageOutcome outcome = survive(AT_10, AT_0, new FeatureCombatRules.Survival(null, true),
				Set.of(), Map.of("RELENTLESS_ENDURANCE", 1));

		assertThat(outcome).isEqualTo(new FeatureCombatRules.DamageOutcome(AT_0, Map.of(), false, false));
	}

	@Test
	void relentlessEnduranceWithoutTheResourceChangesNothing() {
		FeatureCombatRules.DamageOutcome outcome = FeatureCombatRules.survive(AT_10, AT_0,
				new FeatureCombatRules.Survival(null, true), Set.of(), List.of(), Map.of());

		assertThat(outcome.relentlessEnduranceUsed()).isFalse();
		assertThat(outcome.state()).isEqualTo(AT_0);
	}

	// ---------- both ----------

	@Test
	void relentlessRageComesFirstAndSavesTheEndurance() {
		FeatureCombatRules.DamageOutcome outcome = survive(AT_10, AT_0, new FeatureCombatRules.Survival(12, true),
				RAGING, Map.of());

		assertThat(outcome.relentlessRageUsed()).isTrue();
		assertThat(outcome.relentlessEnduranceUsed()).isFalse();
		assertThat(outcome.resourceUses()).isEqualTo(Map.of("RELENTLESS_RAGE", 1));
	}

	@Test
	void relentlessEnduranceAfterAFailedSave() {
		FeatureCombatRules.DamageOutcome outcome = survive(AT_10, AT_0, new FeatureCombatRules.Survival(3, true),
				RAGING, Map.of());

		assertThat(outcome.state().currentHp()).isEqualTo(1);
		assertThat(outcome.relentlessRageUsed()).isFalse();
		assertThat(outcome.relentlessEnduranceUsed()).isTrue();
		assertThat(outcome.resourceUses()).isEqualTo(Map.of("RELENTLESS_RAGE", 1, "RELENTLESS_ENDURANCE", 1));
	}

	@Test
	void onlyWhenTheDamageDropsTheCharacterToZeroWithoutKillingIt() {
		FeatureCombatRules.Survival both = new FeatureCombatRules.Survival(30, true);
		VitalState at5 = new VitalState(5, 0, 0, 0, false);
		VitalState massive = new VitalState(0, 0, 0, 0, true);
		VitalState failure = new VitalState(0, 0, 0, 1, false);

		// still above 0 HP
		assertThat(survive(AT_10, at5, both, RAGING, Map.of()))
				.isEqualTo(new FeatureCombatRules.DamageOutcome(at5, Map.of(), false, false));
		// killed on the spot (massive damage)
		assertThat(survive(AT_10, massive, both, RAGING, Map.of()))
				.isEqualTo(new FeatureCombatRules.DamageOutcome(massive, Map.of(), false, false));
		// already at 0 HP: a death save failure
		assertThat(survive(AT_0, failure, both, RAGING, Map.of()))
				.isEqualTo(new FeatureCombatRules.DamageOutcome(failure, Map.of(), false, false));
	}

	// ---------- end of the effects ----------

	@Test
	void effectsThatEndAtZeroHp() {
		Set<String> active = Set.of("RAGE", "FRENZY", "WILD_SHAPE", "SACRED_WEAPON", "EMPTY_BODY",
				"ELEMENTAL_AFFINITY", "FIENDISH_RESILIENCE_FIRE");

		assertThat(FeatureCombatRules.endedBy(AT_0, active))
				.containsExactlyInAnyOrder("RAGE", "FRENZY", "WILD_SHAPE", "SACRED_WEAPON");
		assertThat(FeatureCombatRules.endedBy(new VitalState(0, 0, 0, 0, true), active))
				.containsExactlyInAnyOrder("RAGE", "FRENZY", "WILD_SHAPE", "SACRED_WEAPON", "EMPTY_BODY");
		assertThat(FeatureCombatRules.endedBy(AT_10, active)).isEmpty();
		// Frenzy ends only with Rage
		assertThat(FeatureCombatRules.endedBy(AT_0, Set.of("FRENZY"))).isEmpty();
	}

	@Test
	void rageEndsFrenzyButFrenzyAloneLeavesRage() {
		Set<String> active = Set.of("RAGE", "FRENZY");

		assertThat(FeatureCombatRules.endedWith("RAGE", active)).containsExactlyInAnyOrder("RAGE", "FRENZY");
		assertThat(FeatureCombatRules.endedWith("FRENZY", active)).containsExactly("FRENZY");
		assertThat(FeatureCombatRules.endedWith("RAGE", Set.of("RAGE"))).containsExactly("RAGE");
		assertThat(FeatureCombatRules.endedWith("WILD_SHAPE", active)).isEmpty();
	}

	@Test
	void theLongRestEndsEverythingButFiendishResilience() {
		assertThat(FeatureCombatRules.endedByLongRest(Set.of("RAGE", "FRENZY", "FIENDISH_RESILIENCE_FIRE")))
				.containsExactlyInAnyOrder("RAGE", "FRENZY");
	}

	@Test
	void frenzyExhaustsWhenRageEnds() {
		assertThat(FeatureCombatRules.exhausts(Set.of("RAGE", "FRENZY"), Set.of("RAGE", "FRENZY"))).isTrue();
		assertThat(FeatureCombatRules.exhausts(Set.of("RAGE"), Set.of("RAGE"))).isFalse();
		assertThat(FeatureCombatRules.exhausts(Set.of("FRENZY"), Set.of("RAGE", "FRENZY"))).isFalse();
	}

	@ParameterizedTest
	@CsvSource({ "0, 1", "5, 6", "6, 6" })
	void oneMoreExhaustionStopsAtSix(int exhaustion, int expected) {
		assertThat(FeatureCombatRules.oneMoreExhaustion(exhaustion)).isEqualTo(expected);
	}

	private static FeatureCombatRules.DamageOutcome survive(VitalState before, VitalState after,
			FeatureCombatRules.Survival survival, Set<String> effects, Map<String, Integer> uses) {
		return FeatureCombatRules.survive(before, after, survival, effects, RESOURCES, uses);
	}
}
