package it.lorenzoscarpa.dnd.srd;

import java.util.List;

/**
 * The row of the class table for one level.
 *
 * @param cantripsKnown null for the classes without cantrips
 * @param spellsKnown   null for the classes that prepare their spells
 * @param slots         slots of levels 1 to 9; the warlock pact slots are at their level
 */
public record CatalogSpellcasting(Integer cantripsKnown, Integer spellsKnown, List<Integer> slots) {
}
