package it.lorenzoscarpa.dnd.campaign;

/**
 * The request is valid but breaks a rule of the domain (422): the character is not the user's,
 * or the user is the campaign's DM.
 */
public class JoinNotAllowedException extends RuntimeException {

	private JoinNotAllowedException(String message) {
		super(message);
	}

	/** Also for a character that does not exist: the response must not reveal which one it is. */
	static JoinNotAllowedException notYourCharacter() {
		return new JoinNotAllowedException("The character does not belong to you");
	}

	static JoinNotAllowedException userIsDm() {
		return new JoinNotAllowedException("The DM cannot join their own campaign with a character");
	}
}
