package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.AbilityKey;
import it.lorenzoscarpa.dnd.character.DamageType;
import it.lorenzoscarpa.dnd.character.Die;

/**
 * The breath weapon of a dragonborn at a character level.
 *
 * @param areaSize feet: length of the cone or of the line
 */
public record CatalogBreathWeapon(DamageType damageType, AreaShape areaShape, int areaSize,
		AbilityKey saveAbility, int diceCount, Die die) {
}
