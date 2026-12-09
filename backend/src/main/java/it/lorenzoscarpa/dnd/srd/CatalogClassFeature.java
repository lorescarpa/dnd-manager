package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.Subclass;
import java.util.List;

/**
 * An SRD feature as the sheet lists it: what the character has and in which order. Kept apart from
 * {@link CatalogFeature}, which holds what the choice rules need.
 *
 * @param subclass   null for a feature of the class
 * @param parentKey  the feature this one is an option of; null for most features (also for some
 *                   options, e.g. {@code metamagic-twinned-spell}: see {@code optionKeys})
 * @param optionKeys the options of the feature, in catalog order; empty without options
 */
public record CatalogClassFeature(String key, String name, Subclass subclass, int level, String parentKey,
		List<String> optionKeys) {

	public CatalogClassFeature {
		optionKeys = List.copyOf(optionKeys);
	}
}
