package it.lorenzoscarpa.dnd.srd;

import java.util.List;

/**
 * A racial trait of the character.
 *
 * @param spellOptions spells to choose from, in the dataset order (only the high elf cantrip)
 */
public record CatalogTrait(String key, String name, List<String> spellOptions) {

	public CatalogTrait {
		spellOptions = List.copyOf(spellOptions);
	}
}
