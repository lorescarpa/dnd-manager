package it.lorenzoscarpa.dnd.character;

/**
 * The request is well formed but the state of the character does not allow the action (e.g.
 * healing a dead character). Becomes 422. A plain exception, so the pure rules can throw it.
 */
public class RuleViolationException extends RuntimeException {

	public RuleViolationException(String message) {
		super(message);
	}
}
