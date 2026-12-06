package it.lorenzoscarpa.dnd.campaign;

/** The join conflicts with the current links (409). */
public class JoinConflictException extends RuntimeException {

	private JoinConflictException(String message) {
		super(message);
	}

	static JoinConflictException characterAlreadyInACampaign() {
		return new JoinConflictException("The character is already in a campaign");
	}

	static JoinConflictException userAlreadyInCampaign() {
		return new JoinConflictException("You already have a character in this campaign");
	}
}
