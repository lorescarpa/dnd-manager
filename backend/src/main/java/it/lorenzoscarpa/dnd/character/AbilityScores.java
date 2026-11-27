package it.lorenzoscarpa.dnd.character;

import jakarta.persistence.Embeddable;

/**
 * The six ability scores of a character (each 1–20; the range is validated at the API boundary
 * and by the database, not here).
 *
 * <p>Also the embedded value of {@link CharacterEntity}: Hibernate builds records through their
 * canonical constructor. Column names live in the entity ({@code @AttributeOverride}), so this
 * type knows nothing about tables.
 */
@Embeddable
public record AbilityScores(
		int strength,
		int dexterity,
		int constitution,
		int intelligence,
		int wisdom,
		int charisma) {

	public int score(AbilityKey ability) {
		return switch (ability) {
			case STR -> strength;
			case DEX -> dexterity;
			case CON -> constitution;
			case INT -> intelligence;
			case WIS -> wisdom;
			case CHA -> charisma;
		};
	}
}
