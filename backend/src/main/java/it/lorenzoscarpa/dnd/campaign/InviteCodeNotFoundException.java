package it.lorenzoscarpa.dnd.campaign;

/** No campaign has this invite code: wrong, or replaced by a newer one. */
public class InviteCodeNotFoundException extends RuntimeException {

	public InviteCodeNotFoundException() {
		super("No campaign with this invite code");
	}
}
