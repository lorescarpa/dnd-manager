package it.lorenzoscarpa.dnd.srd;

/** No catalog entry with that key (404). */
public class SrdNotFoundException extends RuntimeException {

	public SrdNotFoundException(String what) {
		super(what + " not found");
	}
}
