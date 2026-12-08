package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Spent uses and recharge of a custom feature: plain Java, no database. */
class CustomFeatureEntityTest {

	@Test
	void usesCanBeSetFrom0ToTheMaximum() {
		CustomFeatureEntity feature = feature(3, Recharge.SHORT_REST);

		feature.setUsesSpent(3);
		assertThat(feature.getUsesSpent()).isEqualTo(3);
		feature.setUsesSpent(0);
		assertThat(feature.getUsesSpent()).isZero();
	}

	@Test
	void usesAboveTheMaximumAreARuleViolation() {
		CustomFeatureEntity feature = feature(3, Recharge.SHORT_REST);

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> feature.setUsesSpent(4))
				.withMessage("usesSpent must be at most maxUses (3)");
		assertThat(feature.getUsesSpent()).isZero();
	}

	@Test
	void featureWithoutMaximumHasNothingToSpend() {
		CustomFeatureEntity feature = feature(null, null);

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> feature.setUsesSpent(0))
				.withMessage("The custom feature has unlimited uses: nothing to spend");
	}

	@ParameterizedTest(name = "{0} feature, {1} rest → recharged {2}")
	@CsvSource({
			"SHORT_REST, SHORT, true",
			"SHORT_REST, LONG, true",
			"LONG_REST, SHORT, false",
			"LONG_REST, LONG, true",
			"NONE, SHORT, false",
			"NONE, LONG, false" })
	void rechargeDependsOnTheRest(Recharge recharge, String rest, boolean recharged) {
		CustomFeatureEntity feature = feature(2, recharge);
		feature.setUsesSpent(2);
		Set<Recharge> rests = rest.equals("SHORT")
				? EnumSet.of(Recharge.SHORT_REST)
				: EnumSet.of(Recharge.SHORT_REST, Recharge.LONG_REST);

		assertThat(feature.recharge(rests)).isEqualTo(recharged);
		assertThat(feature.getUsesSpent()).isEqualTo(recharged ? 0 : 2);
	}

	@Test
	void rechargeWithNothingSpentReportsNoChange() {
		assertThat(feature(2, Recharge.SHORT_REST).recharge(EnumSet.of(Recharge.SHORT_REST))).isFalse();
		assertThat(feature(null, null).recharge(EnumSet.allOf(Recharge.class))).isFalse();
	}

	private static CustomFeatureEntity feature(Integer maxUses, Recharge recharge) {
		return new CustomFeatureEntity("Battle Cry", null, 1, ActionCost.BONUS_ACTION, maxUses, recharge, null);
	}
}
