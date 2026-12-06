package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.character.RestRules.LongRestOutcome;
import it.lorenzoscarpa.dnd.character.RestRules.ShortRestOutcome;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Pure tests of the rests (docs/domain.md, "Riposi"). */
class RestRulesTest {

	private static final int MAX = 30;

	// ---------- hit dice rolls ----------

	@Test
	void rollsWithinTheHitDieAreValid() {
		assertThat(RestRules.checkHitDiceRolls(List.of(1, 6), Die.D6)).isEmpty();
		assertThat(RestRules.checkHitDiceRolls(List.of(), Die.D6)).isEmpty();
	}

	@Test
	void everyRollOutsideTheHitDieIsAnError() {
		assertThat(RestRules.checkHitDiceRolls(List.of(7, 3, 0), Die.D6)).containsExactly(
				new InvalidField("hitDiceRolls[0]", "must be between 1 and 6 (hit die D6)"),
				new InvalidField("hitDiceRolls[2]", "must be between 1 and 6 (hit die D6)"));
	}

	// ---------- short rest ----------

	@Test
	void eachHitDieHealsItsRollPlusTheConstitutionModifier() {
		ShortRestOutcome outcome = RestRules.shortRest(conscious(10), 1, 5, List.of(4, 6), 2, MAX);

		assertThat(outcome.state().currentHp()).isEqualTo(10 + 6 + 8);
		assertThat(outcome.hitDiceSpent()).isEqualTo(3);
	}

	@Test
	void eachHitDieHealsAtLeast0WithANegativeModifier() {
		// 1 - 2 = -1 → 0 (not subtracted from the other die); 5 - 2 = 3.
		ShortRestOutcome outcome = RestRules.shortRest(conscious(10), 0, 5, List.of(1, 5), -2, MAX);

		assertThat(outcome.state().currentHp()).isEqualTo(13);
		assertThat(outcome.hitDiceSpent()).isEqualTo(2);
	}

	@Test
	void healingStopsAtTheEffectiveMaxHp() {
		ShortRestOutcome outcome = RestRules.shortRest(conscious(25), 0, 5, List.of(10, 10), 0, MAX);

		assertThat(outcome.state().currentHp()).isEqualTo(MAX);
		assertThat(outcome.hitDiceSpent()).isEqualTo(2); // spent anyway
	}

	@Test
	void restWithoutHitDiceChangesNothing() {
		VitalState state = new VitalState(10, 3, 0, 0, false);

		ShortRestOutcome outcome = RestRules.shortRest(state, 2, 5, List.of(), 3, MAX);

		assertThat(outcome).isEqualTo(new ShortRestOutcome(state, 2));
	}

	@Test
	void temporaryHpAreKeptByTheShortRest() {
		ShortRestOutcome outcome = RestRules.shortRest(new VitalState(10, 3, 0, 0, false), 0, 5, List.of(4), 0, MAX);

		assertThat(outcome.state().temporaryHp()).isEqualTo(3);
	}

	@Test
	void hitDiceAt0HpWakeUpTheCharacter() {
		VitalState stable = new VitalState(0, 0, 3, 0, false);

		ShortRestOutcome outcome = RestRules.shortRest(stable, 0, 5, List.of(3), 0, MAX);

		assertThat(outcome.state()).isEqualTo(conscious(3));
		assertThat(outcome.state().status()).isEqualTo(VitalStatus.CONSCIOUS);
	}

	@Test
	void hitDiceThatHeal0LeaveTheCharacterAt0Hp() {
		VitalState unconscious = new VitalState(0, 0, 1, 1, false);

		ShortRestOutcome outcome = RestRules.shortRest(unconscious, 0, 5, List.of(1), -1, MAX);

		assertThat(outcome.state()).isEqualTo(unconscious);
		assertThat(outcome.hitDiceSpent()).isEqualTo(1);
	}

	@ParameterizedTest(name = "level {0}, {1} spent, {2} rolls")
	@CsvSource({ "5, 3, 3", "1, 1, 1", "3, 0, 4" })
	void notEnoughHitDiceIsARuleViolation(int level, int spent, int rolls) {
		List<Integer> values = Collections.nCopies(rolls, 1);

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> RestRules.shortRest(conscious(10), spent, level, values, 0, MAX))
				.withMessage("Not enough hit dice: %d spent, %d available", rolls, level - spent);
	}

	@Test
	void allTheRemainingHitDiceCanBeSpent() {
		assertThat(RestRules.shortRest(conscious(1), 3, 5, List.of(1, 1), 0, MAX).hitDiceSpent()).isEqualTo(5);
	}

	@Test
	void deadCharacterCannotTakeAShortRest() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> RestRules.shortRest(dead(5), 0, 5, List.of(), 0, MAX))
				.withMessage("A dead character cannot rest");
	}

	// ---------- long rest ----------

	@Test
	void longRestRestoresHpAndClearsTemporaryHpAndDeathSaves() {
		LongRestOutcome outcome = RestRules.longRest(new VitalState(4, 7, 0, 0, false), 0, 5, 0, MAX);

		assertThat(outcome.state()).isEqualTo(conscious(MAX));
		assertThat(outcome.exhaustion()).isZero();
	}

	@ParameterizedTest(name = "level {0}, {1} spent → {2} spent")
	@CsvSource({
			"1, 1, 0", // half of 1 is 0: at least 1
			"5, 5, 3", // 5 / 2 = 2
			"6, 6, 3",
			"20, 4, 0", // not below 0
			"8, 0, 0" })
	void longRestGivesBackHalfTheHitDice(int level, int spent, int expected) {
		assertThat(RestRules.longRest(conscious(10), spent, level, 0, MAX).hitDiceSpent()).isEqualTo(expected);
	}

	@Test
	void longRestLowersExhaustionBeforeRestoringHp() {
		// Exhaustion 5 → 4: max still halved. Exhaustion 4 → 3: full max.
		assertThat(RestRules.longRest(conscious(10), 0, 5, 5, MAX).state().currentHp()).isEqualTo(15);
		LongRestOutcome fromFour = RestRules.longRest(conscious(10), 0, 5, 4, MAX);
		assertThat(fromFour.exhaustion()).isEqualTo(3);
		assertThat(fromFour.state().currentHp()).isEqualTo(MAX);
	}

	@Test
	void exhaustionDoesNotGoBelow0() {
		assertThat(RestRules.longRest(conscious(10), 0, 5, 0, MAX).exhaustion()).isZero();
	}

	@Test
	void longRestRequiresAtLeast1Hp() {
		VitalState stable = new VitalState(0, 0, 3, 0, false);

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> RestRules.longRest(stable, 0, 5, 0, MAX))
				.withMessage("A long rest requires at least 1 hit point");
	}

	/** Exhaustion 6 kills without taking the HP: the dead flag must be checked too. */
	@Test
	void deadCharacterWithHpCannotTakeALongRest() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> RestRules.longRest(dead(12), 0, 5, 6, MAX))
				.withMessage("A dead character cannot rest");
	}

	// ---------- helpers ----------

	private static VitalState conscious(int hp) {
		return new VitalState(hp, 0, 0, 0, false);
	}

	private static VitalState dead(int hp) {
		return new VitalState(hp, 0, 0, 0, true);
	}
}
