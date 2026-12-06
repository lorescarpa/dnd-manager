package it.lorenzoscarpa.dnd.character;

/**
 * Dragonborn ancestry: decides the damage type of the breath weapon and of the resistance.
 * Constant names match the API codes (see DraconicAncestry in api.yaml).
 */
public enum DraconicAncestry {
	BLACK(DamageType.ACID),
	BLUE(DamageType.LIGHTNING),
	BRASS(DamageType.FIRE),
	BRONZE(DamageType.LIGHTNING),
	COPPER(DamageType.ACID),
	GOLD(DamageType.FIRE),
	GREEN(DamageType.POISON),
	RED(DamageType.FIRE),
	SILVER(DamageType.COLD),
	WHITE(DamageType.COLD);

	private final DamageType damageType;

	DraconicAncestry(DamageType damageType) {
		this.damageType = damageType;
	}

	public DamageType damageType() {
		return damageType;
	}
}
