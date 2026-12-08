package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.CharacterClass;
import it.lorenzoscarpa.dnd.character.Subclass;
import java.util.List;
import java.util.Map;

/**
 * What the character rules need to know about an SRD feature. A plain value, unlike
 * {@link SrdFeatureEntity}: the rules stay free of JPA and their tests can build it by hand.
 *
 * @param subclass     null for a feature of the class
 * @param choiceCounts choices allowed from each level, sorted by level; empty without choices
 * @param options      by option key
 */
public record CatalogFeature(String key, CharacterClass characterClass, Subclass subclass, int level,
		List<ChoiceCount> choiceCounts, Map<String, Option> options) {

	public record ChoiceCount(int level, int count) {
	}

	/** Prerequisites are null when the option has none. */
	public record Option(String key, Integer minLevel, String requiredFeature, String requiredSpell) {
	}
}
