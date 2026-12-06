package it.lorenzoscarpa.dnd.campaign;

/**
 * The campaign does not exist or the user may not read it. One exception for both cases, so the
 * response cannot reveal that the campaign exists.
 */
public class CampaignNotFoundException extends RuntimeException {

	public CampaignNotFoundException() {
		super("Campaign not found");
	}
}
