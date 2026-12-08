package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** When concentration ends and the DC to keep it (docs/domain.md, "Concentrazione"). */
class ConcentrationRulesTest {

	private static final VitalState CONSCIOUS = new VitalState(10, 0, 0, 0, false);

	@ParameterizedTest
	@EnumSource(names = { "INCAPACITATED", "PARALYZED", "PETRIFIED", "STUNNED", "UNCONSCIOUS" })
	void incapacitatingConditionsEndConcentration(Condition condition) {
		assertThat(CombatRules.endsConcentration(CONSCIOUS, Set.of(condition))).isTrue();
	}

	@ParameterizedTest
	@EnumSource(names = { "INCAPACITATED", "PARALYZED", "PETRIFIED", "STUNNED", "UNCONSCIOUS" },
			mode = EnumSource.Mode.EXCLUDE)
	void otherConditionsDoNot(Condition condition) {
		assertThat(CombatRules.endsConcentration(CONSCIOUS, Set.of(condition))).isFalse();
	}

	@Test
	void zeroHpAndDeathEndConcentration() {
		assertThat(CombatRules.endsConcentration(new VitalState(0, 5, 0, 0, false), Set.of())).isTrue();
		assertThat(CombatRules.endsConcentration(new VitalState(0, 0, 3, 0, false), Set.of())).isTrue(); // stable
		assertThat(CombatRules.endsConcentration(new VitalState(7, 0, 0, 0, true), Set.of())).isTrue(); // exhaustion 6
		assertThat(CombatRules.endsConcentration(new VitalState(1, 0, 0, 0, false),
				EnumSet.of(Condition.PRONE, Condition.POISONED))).isFalse();
	}

	@ParameterizedTest
	@CsvSource({ "1, 10", "19, 10", "21, 10", "22, 11", "23, 11", "45, 22" })
	void checkDcIsHalfTheDamageAtLeast10(int damage, int dc) {
		assertThat(CombatRules.concentrationCheckDc(damage)).isEqualTo(dc);
	}
}
