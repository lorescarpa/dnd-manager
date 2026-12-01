package it.lorenzoscarpa.dnd.character;

/** Rule across two fields, so the Bean Validation annotations generated from api.yaml cannot check it. */
public class CurrentHpExceedsMaxHpException extends RuntimeException {

	public CurrentHpExceedsMaxHpException() {
		super("must be less than or equal to maxHp");
	}
}
