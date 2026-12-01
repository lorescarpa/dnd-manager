package it.lorenzoscarpa.dnd.character;

/** The character changed after the client read it: the client must reload it and try again. */
public class CharacterVersionConflictException extends RuntimeException {

	public CharacterVersionConflictException() {
		super("The character has been modified since it was read");
	}
}
