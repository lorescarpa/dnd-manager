package it.lorenzoscarpa.dnd.character;

import java.util.Set;

/** Damage types the character resists, ignores or takes double damage from. */
public record DamageDefenses(Set<DamageType> resistances, Set<DamageType> immunities,
		Set<DamageType> vulnerabilities) {

	public DamageDefenses {
		resistances = Set.copyOf(resistances);
		immunities = Set.copyOf(immunities);
		vulnerabilities = Set.copyOf(vulnerabilities);
	}

	/** Only the resistances of race and ancestry for now: features and active effects come later. */
	public static DamageDefenses racial(Race race, DraconicAncestry ancestry) {
		return new DamageDefenses(CharacterRules.racialResistances(race, ancestry), Set.of(), Set.of());
	}
}
