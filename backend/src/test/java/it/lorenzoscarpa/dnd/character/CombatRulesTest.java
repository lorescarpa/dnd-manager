package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.character.CombatRules.DamageOutcome;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

/** Pure tests of the combat rules (docs/domain.md, "Danni e punti ferita", "Tiri contro la morte"). */
class CombatRulesTest {

	private static final DamageDefenses NO_DEFENSES = new DamageDefenses(Set.of(), Set.of(), Set.of());
	private static final int MAX = 20;

	// ---------- defenses ----------

	@ParameterizedTest(name = "{0} damage → {1}")
	@CsvSource({
			"7, NONE, 7",
			"7, RESISTANCE, 3", // half, rounded down
			"7, VULNERABILITY, 14",
			"7, RESISTANCE_AND_VULNERABILITY, 6", // halved first, then doubled
			"7, IMMUNITY, 0",
			"7, IMMUNITY_AND_VULNERABILITY, 0",
			"1, RESISTANCE, 0" })
	void defensesChangeTheDamageOfTheirType(int amount, String defense, int expected) {
		Set<DamageType> fire = Set.of(DamageType.FIRE);
		DamageDefenses defenses = new DamageDefenses(
				defense.contains("RESISTANCE") ? fire : Set.of(),
				defense.contains("IMMUNITY") ? fire : Set.of(),
				defense.contains("VULNERABILITY") ? fire : Set.of());

		assertThat(CombatRules.damageAfterDefenses(amount, DamageType.FIRE, defenses)).isEqualTo(expected);
	}

	@Test
	void defensesDoNotChangeOtherDamageTypes() {
		DamageDefenses all = new DamageDefenses(Set.of(DamageType.FIRE), Set.of(DamageType.FIRE), Set.of(DamageType.FIRE));

		assertThat(CombatRules.damageAfterDefenses(7, DamageType.COLD, all)).isEqualTo(7);
	}

	// ---------- damage above 0 HP ----------

	@Test
	void temporaryHpAbsorbDamageFirst() {
		DamageOutcome outcome = damage(conscious(10, 5), 3);

		assertThat(outcome.state()).isEqualTo(conscious(10, 2));
		assertThat(outcome.temporaryHpLost()).isEqualTo(3);
		assertThat(outcome.hpLost()).isZero();
	}

	@Test
	void damageLeftAfterTemporaryHpGoesToHp() {
		DamageOutcome outcome = damage(conscious(10, 5), 8);

		assertThat(outcome.state()).isEqualTo(conscious(7, 0));
		assertThat(outcome.damageAfterDefenses()).isEqualTo(8);
		assertThat(outcome.temporaryHpLost()).isEqualTo(5);
		assertThat(outcome.hpLost()).isEqualTo(3);
	}

	@Test
	void resistanceIsAppliedBeforeTemporaryHp() {
		DamageDefenses fire = new DamageDefenses(Set.of(DamageType.FIRE), Set.of(), Set.of());

		DamageOutcome outcome = CombatRules.takeDamage(conscious(10, 3), 9, DamageType.FIRE, false, fire, MAX);

		assertThat(outcome.damageAfterDefenses()).isEqualTo(4);
		assertThat(outcome.temporaryHpLost()).isEqualTo(3);
		assertThat(outcome.state().currentHp()).isEqualTo(9);
	}

	@Test
	void immuneDamageChangesNothing() {
		DamageDefenses immune = new DamageDefenses(Set.of(), Set.of(DamageType.POISON), Set.of());

		DamageOutcome outcome = CombatRules.takeDamage(conscious(10, 3), 9, DamageType.POISON, false, immune, MAX);

		assertThat(outcome).isEqualTo(new DamageOutcome(conscious(10, 3), 0, 0, 0));
	}

	@Test
	void droppingTo0HpMakesTheCharacterUnconscious() {
		DamageOutcome outcome = damage(conscious(5, 0), 10);

		assertThat(outcome.state().currentHp()).isZero();
		assertThat(outcome.state().status()).isEqualTo(VitalStatus.UNCONSCIOUS);
		assertThat(outcome.hpLost()).isEqualTo(5); // not the 10 of the damage
	}

	@ParameterizedTest(name = "5 HP, {0} damage, effective max HP 20 → dead {1}")
	@CsvSource({ "5, false", "24, false", "25, true", "40, true" })
	void damageLeftOverAt0HpKillsWhenAtLeastTheEffectiveMaxHp(int amount, boolean dead) {
		assertThat(damage(conscious(5, 0), amount).state().dead()).isEqualTo(dead);
	}

	@Test
	void massiveDamageCountsOnlyWhatIsLeftAfterTemporaryHp() {
		// 34 - 10 temporary - 5 HP = 19 left over: less than 20.
		DamageOutcome outcome = damage(conscious(5, 10), 34);

		assertThat(outcome.state().dead()).isFalse();
		assertThat(outcome.state().currentHp()).isZero();
	}

	@Test
	void massiveDamageUsesTheEffectiveMaxHp() {
		// Exhaustion 4 halves max HP 20 to 10: 5 HP + 10 left over kills.
		DamageOutcome outcome = CombatRules.takeDamage(conscious(5, 0), 15, DamageType.SLASHING, false, NO_DEFENSES,
				CharacterRules.effectiveMaxHp(MAX, 4));

		assertThat(outcome.state().dead()).isTrue();
	}

	@Test
	void damageAboveZeroDoesNotTouchDeathSaves() {
		assertThat(damage(conscious(10, 0), 3).state().deathSaveFailures()).isZero();
	}

	// ---------- damage at 0 HP ----------

	@Test
	void damageAt0HpIsOneFailure() {
		DamageOutcome outcome = damage(atZero(1, 1), 3);

		assertThat(outcome.state()).isEqualTo(atZero(1, 2)); // the successes stay
		assertThat(outcome.hpLost()).isZero();
	}

	@Test
	void criticalDamageAt0HpIsTwoFailures() {
		DamageOutcome outcome = CombatRules.takeDamage(atZero(0, 0), 3, DamageType.SLASHING, true, NO_DEFENSES, MAX);

		assertThat(outcome.state()).isEqualTo(atZero(0, 2));
	}

	@Test
	void criticalAboveZeroHpIsAnOrdinaryDamage() {
		DamageOutcome outcome = CombatRules.takeDamage(conscious(10, 0), 3, DamageType.SLASHING, true, NO_DEFENSES, MAX);

		assertThat(outcome.state()).isEqualTo(conscious(7, 0));
	}

	@Test
	void thirdFailureKills() {
		VitalState state = damage(atZero(0, 2), 1).state();

		assertThat(state.deathSaveFailures()).isEqualTo(3);
		assertThat(state.status()).isEqualTo(VitalStatus.DEAD);
	}

	@Test
	void failuresStopAtThree() {
		VitalState state = CombatRules.takeDamage(atZero(0, 2), 1, DamageType.SLASHING, true, NO_DEFENSES, MAX).state();

		assertThat(state.deathSaveFailures()).isEqualTo(3);
		assertThat(state.dead()).isTrue();
	}

	@ParameterizedTest(name = "{0} damage at 0 HP, effective max HP 20 → dead {1}")
	@CsvSource({ "19, false", "20, true" })
	void damageAt0HpKillsWhenAtLeastTheEffectiveMaxHp(int amount, boolean dead) {
		VitalState state = damage(atZero(0, 0), amount).state();

		assertThat(state.dead()).isEqualTo(dead);
		assertThat(state.deathSaveFailures()).isEqualTo(dead ? 0 : 1);
	}

	@Test
	void stableCharacterTakingDamageStartsDyingAgain() {
		VitalState state = damage(stable(), 2).state();

		assertThat(state).isEqualTo(atZero(0, 1));
		assertThat(state.status()).isEqualTo(VitalStatus.UNCONSCIOUS);
	}

	@Test
	void damageAt0HpAbsorbedByTemporaryHpIsNotAFailure() {
		VitalState state = new VitalState(0, 5, 1, 1, false);

		DamageOutcome outcome = damage(state, 4);

		assertThat(outcome.state()).isEqualTo(new VitalState(0, 1, 1, 1, false));
	}

	@Test
	void deadCharacterCannotTakeDamage() {
		assertThatExceptionOfType(RuleViolationException.class).isThrownBy(() -> damage(dead(), 1));
	}

	// ---------- healing ----------

	@Test
	void healingStopsAtTheEffectiveMaxHp() {
		assertThat(CombatRules.heal(conscious(15, 0), 10, MAX)).isEqualTo(conscious(20, 0));
		assertThat(CombatRules.heal(conscious(8, 0), 10, 10)).isEqualTo(conscious(10, 0)); // halved max
	}

	@Test
	void healingKeepsTemporaryHp() {
		assertThat(CombatRules.heal(conscious(5, 4), 3, MAX)).isEqualTo(conscious(8, 4));
	}

	@Test
	void healingAt0HpWakesUpAndResetsDeathSaves() {
		VitalState healed = CombatRules.heal(atZero(2, 2), 3, MAX);

		assertThat(healed).isEqualTo(conscious(3, 0));
		assertThat(CombatRules.heal(stable(), 1, MAX)).isEqualTo(conscious(1, 0));
	}

	@Test
	void deadCharacterCannotBeHealed() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> CombatRules.heal(dead(), 5, MAX))
				.withMessage("A dead character cannot be healed");
	}

	// ---------- temporary HP ----------

	@Test
	void temporaryHpAreReplacedNotAdded() {
		assertThat(CombatRules.setTemporaryHp(conscious(10, 5), 3)).isEqualTo(conscious(10, 3));
		assertThat(CombatRules.setTemporaryHp(conscious(10, 5), 0)).isEqualTo(conscious(10, 0));
	}

	@Test
	void unconsciousCharacterCanGainTemporaryHp() {
		assertThat(CombatRules.setTemporaryHp(atZero(1, 1), 4)).isEqualTo(new VitalState(0, 4, 1, 1, false));
	}

	@Test
	void deadCharacterCannotGainTemporaryHp() {
		assertThatExceptionOfType(RuleViolationException.class).isThrownBy(() -> CombatRules.setTemporaryHp(dead(), 4));
	}

	// ---------- death saves ----------

	@ParameterizedTest(name = "roll {0} → {1} successes, {2} failures")
	@CsvSource({ "10, 2, 1", "19, 2, 1", "9, 1, 2", "2, 1, 2", "1, 1, 3" })
	void deathSaveAgainstDc10(int roll, int successes, int failures) {
		VitalState state = CombatRules.rollDeathSave(atZero(1, 1), roll);

		assertThat(state.deathSaveSuccesses()).isEqualTo(successes);
		assertThat(state.deathSaveFailures()).isEqualTo(failures);
	}

	@Test
	void natural20BringsBackTo1Hp() {
		assertThat(CombatRules.rollDeathSave(atZero(0, 2), 20)).isEqualTo(conscious(1, 0));
	}

	@Test
	void thirdSuccessMakesTheCharacterStable() {
		VitalState state = CombatRules.rollDeathSave(atZero(2, 2), 15);

		assertThat(state).isEqualTo(stable()); // the failures reset too
		assertThat(state.status()).isEqualTo(VitalStatus.STABLE);
	}

	@Test
	void thirdFailureOfADeathSaveKills() {
		assertThat(CombatRules.rollDeathSave(atZero(2, 2), 5).status()).isEqualTo(VitalStatus.DEAD);
	}

	@Test
	void natural1WithTwoFailuresStopsAtThree() {
		VitalState state = CombatRules.rollDeathSave(atZero(0, 2), 1);

		assertThat(state.deathSaveFailures()).isEqualTo(3);
		assertThat(state.dead()).isTrue();
	}

	static Stream<VitalState> notUnconscious() {
		return Stream.of(conscious(5, 0), stable(), dead());
	}

	@ParameterizedTest
	@MethodSource("notUnconscious")
	void deathSaveOnlyWhenUnconscious(VitalState state) {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> CombatRules.rollDeathSave(state, 10))
				.withMessageStartingWith("Only an unconscious character at 0 hit points");
	}

	// ---------- stabilize and revive ----------

	@Test
	void stabilizeKeeps0HpAndStopsTheDeathSaves() {
		VitalState state = CombatRules.stabilize(atZero(1, 2));

		assertThat(state).isEqualTo(stable());
		assertThat(state.status()).isEqualTo(VitalStatus.STABLE);
	}

	@ParameterizedTest
	@MethodSource("notUnconscious")
	void stabilizeOnlyWhenUnconscious(VitalState state) {
		assertThatExceptionOfType(RuleViolationException.class).isThrownBy(() -> CombatRules.stabilize(state));
	}

	@Test
	void reviveBringsBackTo1HpWithDeathSavesReset() {
		VitalState dead = new VitalState(0, 4, 1, 3, true);

		assertThat(CombatRules.revive(dead, 5)).isEqualTo(conscious(1, 4));
	}

	@Test
	void reviveOnlyWhenDead() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> CombatRules.revive(atZero(0, 2), 0))
				.withMessage("Only a dead character can be revived");
	}

	@Test
	void reviveRequiresExhaustionBelow6() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> CombatRules.revive(dead(), 6))
				.withMessage("Reduce the exhaustion level below 6 before reviving the character");
	}

	// ---------- exhaustion ----------

	@ParameterizedTest(name = "max HP {0}, {1} HP, exhaustion {2} → {3} HP")
	@CsvSource({
			"20, 20, 3, 20",
			"20, 20, 4, 10",
			"21, 21, 4, 10", // halved rounding down
			"20, 7, 4, 7",
			"20, 20, 5, 10" })
	void exhaustion4OrMoreLowersHpToTheHalvedMax(int maxHp, int hp, int level, int expectedHp) {
		assertThat(CombatRules.changeExhaustion(conscious(hp, 0), level, maxHp).currentHp()).isEqualTo(expectedHp);
	}

	@Test
	void exhaustion6Kills() {
		assertThat(CombatRules.changeExhaustion(conscious(20, 0), 6, MAX).status()).isEqualTo(VitalStatus.DEAD);
	}

	@Test
	void loweringExhaustionDoesNotRevive() {
		VitalState state = CombatRules.changeExhaustion(dead(), 5, MAX);

		assertThat(state.dead()).isTrue();
	}

	// ---------- helpers ----------

	private static DamageOutcome damage(VitalState state, int amount) {
		return CombatRules.takeDamage(state, amount, DamageType.SLASHING, false, NO_DEFENSES, MAX);
	}

	private static VitalState conscious(int hp, int temporaryHp) {
		return new VitalState(hp, temporaryHp, 0, 0, false);
	}

	private static VitalState atZero(int successes, int failures) {
		return new VitalState(0, 0, successes, failures, false);
	}

	private static VitalState stable() {
		return new VitalState(0, 0, 3, 0, false);
	}

	private static VitalState dead() {
		return new VitalState(0, 0, 0, 3, true);
	}
}
