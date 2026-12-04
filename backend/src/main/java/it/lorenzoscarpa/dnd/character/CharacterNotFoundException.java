package it.lorenzoscarpa.dnd.character;

/**
 * The character does not exist or the user may not read it. One exception for both cases, with no
 * details, so the response cannot reveal that the character exists.
 */
public class CharacterNotFoundException extends RuntimeException {

	public CharacterNotFoundException() {
		super("Character not found");
	}
}
