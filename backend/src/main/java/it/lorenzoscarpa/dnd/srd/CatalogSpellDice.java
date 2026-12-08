package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.DamageType;
import it.lorenzoscarpa.dnd.character.Die;

/**
 * A row of {@code srd_spell_dice}: the dice of one damage or healing entry from a level on.
 *
 * @param position   separates the damage entries of different types (Flame Strike)
 * @param damageType null for healing, and for damage whose type the caster chooses
 * @param scaling    SLOT: {@code level} is the slot level; CHARACTER: the character level (cantrips)
 * @param die        null with {@code diceCount} 0 (a fixed value)
 * @param addsModifier the spellcasting modifier is added to the result ("1d8 + MOD")
 */
public record CatalogSpellDice(Effect effect, int position, DamageType damageType, Scaling scaling, int level,
		int diceCount, Die die, int bonus, boolean addsModifier) {

	public enum Effect {
		DAMAGE, HEALING
	}

	public enum Scaling {
		SLOT, CHARACTER
	}
}
