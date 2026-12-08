package it.lorenzoscarpa.dnd.character;

import java.util.Optional;

/**
 * SRD 5.1 classes, with the class data the rules need. Constant names match the API codes (see
 * CharacterClass in api.yaml).
 */
public enum CharacterClass {
	BARBARIAN(Die.D12, 3, null, 0),
	BARD(Die.D8, 3, AbilityKey.CHA, 1),
	CLERIC(Die.D8, 1, AbilityKey.WIS, 1),
	DRUID(Die.D8, 2, AbilityKey.WIS, 1),
	FIGHTER(Die.D10, 3, null, 0),
	MONK(Die.D8, 3, null, 0),
	PALADIN(Die.D10, 3, AbilityKey.CHA, 2),
	RANGER(Die.D10, 3, AbilityKey.WIS, 2),
	ROGUE(Die.D8, 3, null, 0),
	SORCERER(Die.D6, 1, AbilityKey.CHA, 1),
	WARLOCK(Die.D8, 1, AbilityKey.CHA, 1),
	WIZARD(Die.D6, 2, AbilityKey.INT, 1);

	private final Die hitDie;
	private final int subclassLevel;
	private final AbilityKey spellcastingAbility;
	private final int spellcastingLevel;

	CharacterClass(Die hitDie, int subclassLevel, AbilityKey spellcastingAbility, int spellcastingLevel) {
		this.hitDie = hitDie;
		this.subclassLevel = subclassLevel;
		this.spellcastingAbility = spellcastingAbility;
		this.spellcastingLevel = spellcastingLevel;
	}

	public Die hitDie() {
		return hitDie;
	}

	/** Level at which the class chooses its subclass. */
	public int subclassLevel() {
		return subclassLevel;
	}

	/** Empty for classes without spells, and for paladins and rangers before level 2. */
	public Optional<AbilityKey> spellcastingAbility(int level) {
		return spellcastingAbility != null && level >= spellcastingLevel
				? Optional.of(spellcastingAbility)
				: Optional.empty();
	}
}
