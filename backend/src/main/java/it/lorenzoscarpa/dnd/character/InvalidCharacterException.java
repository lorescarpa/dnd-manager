package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.common.error.InvalidField;
import java.util.List;

/**
 * Rules across fields (subrace for the race, subclass for class and level, …) that the Bean
 * Validation annotations generated from api.yaml cannot check. Answered with 400 and the list of
 * invalid fields, like the generated validation.
 */
public class InvalidCharacterException extends RuntimeException {

	private final List<InvalidField> errors;

	public InvalidCharacterException(List<InvalidField> errors) {
		super("Invalid character: " + errors);
		this.errors = List.copyOf(errors);
	}

	public List<InvalidField> getErrors() {
		return errors;
	}
}
