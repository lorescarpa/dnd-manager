package it.lorenzoscarpa.dnd.character;

/**
 * The character does not have the feature (not among the {@code features} of its sheet): 404, as a
 * resource the character does not have.
 */
public class FeatureNotFoundException extends RuntimeException {

	public FeatureNotFoundException(String key) {
		super("The character has no feature " + key);
	}
}
