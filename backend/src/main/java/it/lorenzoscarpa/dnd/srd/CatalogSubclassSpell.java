package it.lorenzoscarpa.dnd.srd;

/**
 * A spell given by a subclass.
 *
 * @param minLevel        character level from which it is given
 * @param requiredFeature the feature choice that gives it (a Land terrain); null if none is needed
 */
public record CatalogSubclassSpell(CatalogSpell spell, int minLevel, String requiredFeature) {
}
