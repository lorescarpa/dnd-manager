package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.srd.CatalogSpell;
import it.lorenzoscarpa.dnd.srd.CatalogSpellcasting;
import it.lorenzoscarpa.dnd.srd.CatalogSubclassSpell;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The catalog data about the spells of one character, loaded once per request by
 * {@link CharacterSpellDataLoader}: for the rules and for the spells of the sheet.
 *
 * @param table          the class table at the character level; empty for the classes without spells
 * @param spells         the saved (or requested) spells found in the catalog, by key
 * @param subclassSpells the spells given by the subclass, at any level
 * @param concentration  the spell the character is concentrating on; empty if none
 */
record CharacterSpellData(Optional<CatalogSpellcasting> table, Map<String, CatalogSpell> spells,
		List<CatalogSubclassSpell> subclassSpells, Optional<CatalogSpell> concentration) {
}
