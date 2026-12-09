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
}
