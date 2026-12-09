package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.srd.CatalogClassFeature;
import it.lorenzoscarpa.dnd.srd.CatalogTrait;
import java.util.List;
import java.util.Optional;

/**
 * What the automated features of one character need from the catalog, computed once per request by
 * {@link CharacterFeatureDataLoader}: for the rules and for the sheet.
 *
 * @param resources     the resources the character has, in the order of the sheet
 * @param owner         who has the features, with the class table at the character level
 * @param classFeatures every feature of the class, options included, in catalog order
 * @param traits        the traits of the race and subrace
 */
record CharacterFeatureData(List<ResourceDefinition> resources, FeatureRules.Owner owner,
		List<CatalogClassFeature> classFeatures, List<CatalogTrait> traits) {

	CharacterFeatureData {
		resources = List.copyOf(resources);
		classFeatures = List.copyOf(classFeatures);
		traits = List.copyOf(traits);
	}

	Optional<ResourceDefinition> resource(String key) {
		return resources.stream().filter(resource -> resource.key().equals(key)).findFirst();
	}
}
