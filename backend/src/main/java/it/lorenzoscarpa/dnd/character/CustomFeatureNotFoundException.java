package it.lorenzoscarpa.dnd.character;

/** The custom feature does not exist or belongs to another character (404). */
public class CustomFeatureNotFoundException extends RuntimeException {

	public CustomFeatureNotFoundException() {
		super("Custom feature not found");
	}
}
