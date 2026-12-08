package it.lorenzoscarpa.dnd.character;

/** The character does not have the resource (404), as {@link CustomFeatureNotFoundException}. */
public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String key) {
		super("The character has no resource " + key);
	}
}
