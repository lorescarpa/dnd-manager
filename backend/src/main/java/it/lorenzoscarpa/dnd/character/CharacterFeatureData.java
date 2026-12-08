package it.lorenzoscarpa.dnd.character;

import java.util.List;
import java.util.Optional;

/**
 * What the automated features of one character need from the catalog, computed once per request by
 * {@link CharacterFeatureDataLoader}: for the rules and for the sheet.
 *
 * @param resources the resources the character has, in the order of the sheet
 */
record CharacterFeatureData(List<ResourceDefinition> resources) {

	CharacterFeatureData {
		resources = List.copyOf(resources);
	}

	Optional<ResourceDefinition> resource(String key) {
		return resources.stream().filter(resource -> resource.key().equals(key)).findFirst();
	}
}
