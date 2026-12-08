package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.CharacterClass;
import java.util.Set;

/** What the character rules and the sheet need to know about an SRD spell; see {@link CatalogFeature}. */
public record CatalogSpell(String key, String name, int level, Set<CharacterClass> classes) {
}
