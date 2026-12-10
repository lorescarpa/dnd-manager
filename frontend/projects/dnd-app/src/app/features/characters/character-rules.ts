import { AbilityKey, CharacterClass, Race, SkillKey, Subclass, Subrace } from '../../api';

/*
 * The simple SRD 5.1 rules that docs/api.yaml writes on the character fields, so that the form
 * can check them before the request. The backend checks them again with the complex ones.
 */

export const ABILITIES: readonly AbilityKey[] = ['STR', 'DEX', 'CON', 'INT', 'WIS', 'CHA'];

/** Ability of each skill (fixed in the SRD). */
export const SKILL_ABILITY: Record<SkillKey, AbilityKey> = {
  ACROBATICS: 'DEX',
  ANIMAL_HANDLING: 'WIS',
  ARCANA: 'INT',
  ATHLETICS: 'STR',
  DECEPTION: 'CHA',
  HISTORY: 'INT',
  INSIGHT: 'WIS',
  INTIMIDATION: 'CHA',
  INVESTIGATION: 'INT',
  MEDICINE: 'WIS',
  NATURE: 'INT',
  PERCEPTION: 'WIS',
  PERFORMANCE: 'CHA',
  PERSUASION: 'CHA',
  RELIGION: 'INT',
  SLEIGHT_OF_HAND: 'DEX',
  STEALTH: 'DEX',
  SURVIVAL: 'WIS',
};

export const SKILLS = Object.keys(SKILL_ABILITY) as SkillKey[];

/** Race of each subrace. */
export const SUBRACE_RACE: Record<Subrace, Race> = {
  HILL_DWARF: 'DWARF',
  HIGH_ELF: 'ELF',
  LIGHTFOOT_HALFLING: 'HALFLING',
  ROCK_GNOME: 'GNOME',
};

/** Class of each SRD subclass; CUSTOM fits every class. */
export const SUBCLASS_CLASS: Record<Exclude<Subclass, 'CUSTOM'>, CharacterClass> = {
  BERSERKER: 'BARBARIAN',
  LORE: 'BARD',
  LIFE: 'CLERIC',
  LAND: 'DRUID',
  CHAMPION: 'FIGHTER',
  OPEN_HAND: 'MONK',
  DEVOTION: 'PALADIN',
  HUNTER: 'RANGER',
  THIEF: 'ROGUE',
  DRACONIC: 'SORCERER',
  FIEND: 'WARLOCK',
  EVOCATION: 'WIZARD',
};

/** Subraces of a race: empty when the race has none. */
export function subracesOf(race: Race | ''): Subrace[] {
  return (Object.keys(SUBRACE_RACE) as Subrace[]).filter(
    (subrace) => SUBRACE_RACE[subrace] === race,
  );
}

export function needsSubrace(race: Race | ''): boolean {
  return subracesOf(race).length > 0;
}

export function needsDraconicAncestry(race: Race | ''): boolean {
  return race === 'DRAGONBORN';
}

/** Subclasses a class may take: its own and CUSTOM. */
export function subclassesOf(characterClass: CharacterClass | ''): Subclass[] {
  if (characterClass === '') {
    return [];
  }
  const own = (Object.keys(SUBCLASS_CLASS) as Exclude<Subclass, 'CUSTOM'>[]).filter(
    (subclass) => SUBCLASS_CLASS[subclass] === characterClass,
  );
  return [...own, 'CUSTOM'];
}

/** Level at which the class gets its subclass. */
export function subclassLevel(characterClass: CharacterClass): number {
  switch (characterClass) {
    case 'CLERIC':
    case 'SORCERER':
    case 'WARLOCK':
      return 1;
    case 'DRUID':
    case 'WIZARD':
      return 2;
    default:
      return 3;
  }
}

/** Skills with expertise allowed: rogue 2 from level 1 and 4 from 6, bard 2 from 3 and 4 from 10. */
export function expertiseLimit(characterClass: CharacterClass | '', level: number): number {
  if (characterClass === 'ROGUE') {
    return level >= 6 ? 4 : 2;
  }
  if (characterClass === 'BARD') {
    return level >= 10 ? 4 : level >= 3 ? 2 : 0;
  }
  return 0;
}

/** ⌊(score − 10) / 2⌋ */
export function abilityModifier(score: number): number {
  return Math.floor((score - 10) / 2);
}

/** Modifier with its sign, as on the character sheet: "+2", "0", "−1". */
export function formatModifier(modifier: number): string {
  if (modifier > 0) {
    return `+${modifier}`;
  }
  return modifier < 0 ? `−${-modifier}` : '0';
}

/** Maximum current HP: the max HP, halved (rounded down) with exhaustion 4 or more. */
export function effectiveMaxHp(maxHp: number, exhaustion: number): number {
  return exhaustion >= 4 ? Math.floor(maxHp / 2) : maxHp;
}
