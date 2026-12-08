package it.lorenzoscarpa.dnd.character;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * A spell saved in the sheet, by catalog key: known, or in the spellbook of a wizard. As
 * {@link FeatureChoice}, a value stored as a row of the collection table.
 *
 * @param prepared always false for cantrips and for the classes that do not prepare spells
 */
@Embeddable
public record CharacterSpell(
		@Column(name = "spell_key", nullable = false) String spell,
		@Column(nullable = false) boolean prepared) {
}
