package it.lorenzoscarpa.dnd.character;

/**
 * Another request changed or deleted the character: the client's version is out of date, or the
 * conflict happened while our transaction was running. The client must reload it and try again.
 */
public class CharacterVersionConflictException extends RuntimeException {

	public CharacterVersionConflictException() {
		super("The character was modified or deleted by another request");
	}
}
