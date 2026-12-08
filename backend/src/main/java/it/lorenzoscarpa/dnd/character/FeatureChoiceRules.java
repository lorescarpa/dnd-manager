package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.srd.CatalogFeature;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Rule "Scelte dei privilegi" of docs/domain.md, checked against the SRD catalog. Pure: the
 * catalog data comes in as plain values, so the rule is tested without a database.
 */
final class FeatureChoiceRules {

	private FeatureChoiceRules() {
	}

	/**
	 * @param choices     in the order of the request, for the index in the error field
	 * @param features    every feature of the character class (options included), by key
	 * @param knownSpells the spells of the character, for the options that require one
	 */
	static List<InvalidField> check(List<FeatureChoice> choices, CharacterClass characterClass, Subclass subclass,
			int level, Map<String, CatalogFeature> features, Set<String> knownSpells) {
		List<InvalidField> errors = new ArrayList<>();
		Set<String> chosenOptions = choices.stream().map(FeatureChoice::option).collect(Collectors.toSet());
		Map<String, Integer> choicesPerFeature = new HashMap<>();
		for (int i = 0; i < choices.size(); i++) {
			FeatureChoice choice = choices.get(i);
			String featureField = "featureChoices[" + i + "].feature";
			String optionField = "featureChoices[" + i + "].option";
			CatalogFeature feature = features.get(choice.feature());
			String featureError = featureError(feature, characterClass, subclass, level);
			if (featureError != null) {
				errors.add(new InvalidField(featureField, featureError));
				continue;
			}
			int count = choicesPerFeature.merge(feature.key(), 1, Integer::sum);
			int allowed = allowedChoices(feature, level);
			if (count > allowed) {
				errors.add(new InvalidField(featureField, "allows at most " + allowed + " choices at level " + level));
			}
			CatalogFeature.Option option = feature.options().get(choice.option());
			if (option == null) {
				errors.add(new InvalidField(optionField, "is not an option of " + feature.key()));
				continue;
			}
			if (option.minLevel() != null && level < option.minLevel()) {
				errors.add(new InvalidField(optionField, "requires level " + option.minLevel()));
			}
			if (option.requiredFeature() != null && !chosenOptions.contains(option.requiredFeature())) {
				errors.add(new InvalidField(optionField, "requires the choice " + option.requiredFeature()));
			}
			if (option.requiredSpell() != null && !knownSpells.contains(option.requiredSpell())) {
				errors.add(new InvalidField(optionField, "requires the spell " + option.requiredSpell()));
			}
		}
		return errors;
	}

	/**
	 * Choices allowed at the level: the count of the last row at or below it (e.g. eldritch
	 * invocations: 2 from level 2, 3 from level 5), 0 before the first row.
	 */
	static int allowedChoices(CatalogFeature feature, int level) {
		int allowed = 0;
		for (CatalogFeature.ChoiceCount row : feature.choiceCounts()) {
			if (row.level() <= level) {
				allowed = row.count();
			}
		}
		return allowed;
	}

	/** Null when the character has the feature and it has options to choose. */
	private static String featureError(CatalogFeature feature, CharacterClass characterClass, Subclass subclass,
			int level) {
		if (feature == null) {
			return "is not a feature of " + characterClass;
		}
		if (feature.subclass() != null && feature.subclass() != subclass) {
			return "is a feature of subclass " + feature.subclass();
		}
		if (level < feature.level()) {
			return "is available from level " + feature.level();
		}
		if (feature.choiceCounts().isEmpty()) {
			return "has no options to choose";
		}
		return null;
	}
}
