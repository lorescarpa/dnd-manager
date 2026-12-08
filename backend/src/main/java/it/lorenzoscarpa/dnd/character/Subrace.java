package it.lorenzoscarpa.dnd.character;

import java.util.Arrays;
import java.util.Optional;

/**
 * SRD 5.1 subraces, each of a single race. Constant names match the API codes (see Subrace in
 * api.yaml).
 */
public enum Subrace {
	HILL_DWARF(Race.DWARF),
	HIGH_ELF(Race.ELF),
	LIGHTFOOT_HALFLING(Race.HALFLING),
	ROCK_GNOME(Race.GNOME);

	private final Race race;

	Subrace(Race race) {
		this.race = race;
	}

	public Race race() {
		return race;
	}

	/** The SRD has at most one subrace per race: that one is the only valid value. */
	public static Optional<Subrace> of(Race race) {
		return Arrays.stream(values()).filter(subrace -> subrace.race == race).findFirst();
	}
}
