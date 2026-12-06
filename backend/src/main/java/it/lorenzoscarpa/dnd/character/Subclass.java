package it.lorenzoscarpa.dnd.character;

/**
 * The 12 SRD 5.1 subclasses, one per class, plus CUSTOM: valid for every class, with a free name
 * and no automatic effect. Constant names match the API codes (see Subclass in api.yaml).
 */
public enum Subclass {
	BERSERKER(CharacterClass.BARBARIAN),
	LORE(CharacterClass.BARD),
	LIFE(CharacterClass.CLERIC),
	LAND(CharacterClass.DRUID),
	CHAMPION(CharacterClass.FIGHTER),
	OPEN_HAND(CharacterClass.MONK),
	DEVOTION(CharacterClass.PALADIN),
	HUNTER(CharacterClass.RANGER),
	THIEF(CharacterClass.ROGUE),
	DRACONIC(CharacterClass.SORCERER),
	FIEND(CharacterClass.WARLOCK),
	EVOCATION(CharacterClass.WIZARD),
	CUSTOM(null);

	private final CharacterClass characterClass;

	Subclass(CharacterClass characterClass) {
		this.characterClass = characterClass;
	}

	public boolean belongsTo(CharacterClass characterClass) {
		return this == CUSTOM || this.characterClass == characterClass;
	}
}
