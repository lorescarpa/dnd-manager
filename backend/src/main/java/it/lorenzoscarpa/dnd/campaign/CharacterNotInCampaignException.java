package it.lorenzoscarpa.dnd.campaign;

/**
 * The character is not linked to this campaign (or does not exist). Thrown only to users who can
 * read the campaign, whose participant list already shows which characters are linked.
 */
public class CharacterNotInCampaignException extends RuntimeException {

	public CharacterNotInCampaignException() {
		super("Character not found in this campaign");
	}
}
