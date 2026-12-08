package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.srd.CatalogFeature;
import it.lorenzoscarpa.dnd.srd.CatalogFeature.ChoiceCount;
import it.lorenzoscarpa.dnd.srd.CatalogFeature.Option;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Rule "Scelte dei privilegi" of docs/domain.md, on a small warlock catalog written by hand (the
 * real one is checked in CharacterSrdServiceTest).
 */
class FeatureChoiceRulesTest {

	/** Eldritch invocations as in the SRD: 2 from level 2, 3 from level 5. */
	private static final CatalogFeature INVOCATIONS = feature("eldritch-invocations", null, 2,
			List.of(new ChoiceCount(2, 2), new ChoiceCount(5, 3)),
			new Option("agonizing-blast", null, null, "eldritch-blast"),
			new Option("armor-of-shadows", null, null, null),
			new Option("devils-sight", null, null, null),
			new Option("mire-the-mind", 5, null, null),
			new Option("thirsting-blade", 5, "pact-of-the-blade", null));

	private static final CatalogFeature PACT_BOON = feature("pact-boon", null, 3,
			List.of(new ChoiceCount(3, 1)),
			new Option("pact-of-the-blade", null, null, null),
			new Option("pact-of-the-tome", null, null, null));

	/** A feature of the Fiend subclass, with a made-up choice to test the subclass check. */
	private static final CatalogFeature FIEND_CHOICE = feature("fiend-choice", Subclass.FIEND, 1,
			List.of(new ChoiceCount(1, 1)),
			new Option("fiend-option", null, null, null));

	private static final CatalogFeature PACT_MAGIC = feature("pact-magic", null, 1, List.of());

	private static final Map<String, CatalogFeature> CATALOG = Map.of(
			INVOCATIONS.key(), INVOCATIONS,
			PACT_BOON.key(), PACT_BOON,
			FIEND_CHOICE.key(), FIEND_CHOICE,
			PACT_MAGIC.key(), PACT_MAGIC);

	// ---------- valid ----------

	@Test
	void choicesWithinTheRulesAreValid() {
		assertThat(check(5, Subclass.FIEND, Set.of("eldritch-blast"),
				choice("eldritch-invocations", "agonizing-blast"),
				choice("eldritch-invocations", "mire-the-mind"),
				choice("eldritch-invocations", "thirsting-blade"),
				choice("pact-boon", "pact-of-the-blade"),
				choice("fiend-choice", "fiend-option"))).isEmpty();
	}

	@Test
	void noChoicesAreValid() {
		assertThat(check(1, null, Set.of())).isEmpty();
	}

	// ---------- the feature ----------

	@Test
	void featureMustBeOfTheClass() {
		assertThat(check(5, null, Set.of(), choice("fighting-style", "defense"))).containsExactly(
				new InvalidField("featureChoices[0].feature", "is not a feature of WARLOCK"));
	}

	@Test
	void subclassFeatureNeedsThatSubclass() {
		assertThat(check(5, null, Set.of(), choice("fiend-choice", "fiend-option"))).containsExactly(
				new InvalidField("featureChoices[0].feature", "is a feature of subclass FIEND"));
		assertThat(check(5, Subclass.CUSTOM, Set.of(), choice("fiend-choice", "fiend-option"))).containsExactly(
				new InvalidField("featureChoices[0].feature", "is a feature of subclass FIEND"));
	}

	@Test
	void featureMustBeAvailableAtTheLevel() {
		assertThat(check(3, null, Set.of(), choice("pact-boon", "pact-of-the-tome"))).isEmpty();
		assertThat(check(2, null, Set.of(), choice("pact-boon", "pact-of-the-tome"))).containsExactly(
				new InvalidField("featureChoices[0].feature", "is available from level 3"));
	}

	@Test
	void featureWithoutChoicesIsRejected() {
		assertThat(check(5, null, Set.of(), choice("pact-magic", "anything"))).containsExactly(
				new InvalidField("featureChoices[0].feature", "has no options to choose"));
	}

	// ---------- number of choices ----------

	@Test
	void choicesBeyondTheCountOfTheLevelAreRejected() {
		FeatureChoice[] three = {
				choice("eldritch-invocations", "armor-of-shadows"),
				choice("eldritch-invocations", "devils-sight"),
				choice("eldritch-invocations", "agonizing-blast") };

		assertThat(check(5, null, Set.of("eldritch-blast"), three)).isEmpty();
		assertThat(check(4, null, Set.of("eldritch-blast"), three)).containsExactly(
				new InvalidField("featureChoices[2].feature", "allows at most 2 choices at level 4"));
	}

	@Test
	void choicesAreCountedPerFeature() {
		assertThat(check(3, null, Set.of(),
				choice("eldritch-invocations", "armor-of-shadows"),
				choice("pact-boon", "pact-of-the-tome"),
				choice("eldritch-invocations", "devils-sight"))).isEmpty();
	}

	@ParameterizedTest(name = "level {0}: {1}")
	@CsvSource({ "1, 0", "2, 2", "4, 2", "5, 3", "20, 3" })
	void allowedChoicesComeFromTheLastRowAtOrBelowTheLevel(int level, int allowed) {
		assertThat(FeatureChoiceRules.allowedChoices(INVOCATIONS, level)).isEqualTo(allowed);
	}

	// ---------- the option ----------

	@Test
	void optionMustBelongToTheFeature() {
		assertThat(check(3, null, Set.of(), choice("pact-boon", "devils-sight"))).containsExactly(
				new InvalidField("featureChoices[0].option", "is not an option of pact-boon"));
	}

	@Test
	void optionMinimumLevel() {
		assertThat(check(4, null, Set.of(), choice("eldritch-invocations", "mire-the-mind"))).containsExactly(
				new InvalidField("featureChoices[0].option", "requires level 5"));
	}

	@Test
	void optionThatRequiresAnotherChoice() {
		assertThat(check(5, null, Set.of(),
				choice("eldritch-invocations", "thirsting-blade"),
				choice("pact-boon", "pact-of-the-tome"))).containsExactly(
						new InvalidField("featureChoices[0].option", "requires the choice pact-of-the-blade"));
	}

	@Test
	void optionThatRequiresASpell() {
		assertThat(check(2, null, Set.of("fire-bolt"), choice("eldritch-invocations", "agonizing-blast")))
				.containsExactly(new InvalidField("featureChoices[0].option", "requires the spell eldritch-blast"));
	}

	@Test
	void everyErrorIsReported() {
		assertThat(check(4, null, Set.of(),
				choice("eldritch-invocations", "mire-the-mind"),
				choice("eldritch-invocations", "thirsting-blade"),
				choice("eldritch-invocations", "nope"),
				choice("pact-magic", "nope"))).containsExactly(
						new InvalidField("featureChoices[0].option", "requires level 5"),
						new InvalidField("featureChoices[1].option", "requires level 5"),
						new InvalidField("featureChoices[1].option", "requires the choice pact-of-the-blade"),
						new InvalidField("featureChoices[2].feature", "allows at most 2 choices at level 4"),
						new InvalidField("featureChoices[2].option", "is not an option of eldritch-invocations"),
						new InvalidField("featureChoices[3].feature", "has no options to choose"));
	}

	// ---------- helpers ----------

	private static List<InvalidField> check(int level, Subclass subclass, Set<String> knownSpells,
			FeatureChoice... choices) {
		return FeatureChoiceRules.check(List.of(choices), CharacterClass.WARLOCK, subclass, level, CATALOG,
				knownSpells);
	}

	private static FeatureChoice choice(String feature, String option) {
		return new FeatureChoice(feature, option);
	}

	private static CatalogFeature feature(String key, Subclass subclass, int level, List<ChoiceCount> counts,
			Option... options) {
		return new CatalogFeature(key, CharacterClass.WARLOCK, subclass, level, counts,
				Arrays.stream(options).collect(Collectors.toMap(Option::key, Function.identity())));
	}
}
