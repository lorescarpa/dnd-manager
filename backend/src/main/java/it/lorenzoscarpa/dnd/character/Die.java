package it.lorenzoscarpa.dnd.character;

/** Damage and hit dice. Constant names match the API codes (see Die in api.yaml). */
public enum Die {
	D4(4), D6(6), D8(8), D10(10), D12(12);

	private final int faces;

	Die(int faces) {
		this.faces = faces;
	}

	public int faces() {
		return faces;
	}
}
