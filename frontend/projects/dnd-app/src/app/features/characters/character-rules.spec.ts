import {
  SKILLS,
  abilityModifier,
  effectiveMaxHp,
  expertiseLimit,
  formatModifier,
  needsDraconicAncestry,
  needsSubrace,
  subclassLevel,
  subclassesOf,
  subracesOf,
} from './character-rules';

describe('character rules', () => {
  it('lists the 18 skills', () => {
    expect(SKILLS).toHaveLength(18);
  });

  it('gives the subraces of the races that have one', () => {
    expect(subracesOf('DWARF')).toEqual(['HILL_DWARF']);
    expect(subracesOf('ELF')).toEqual(['HIGH_ELF']);
    expect(subracesOf('HALFLING')).toEqual(['LIGHTFOOT_HALFLING']);
    expect(subracesOf('GNOME')).toEqual(['ROCK_GNOME']);
    expect(subracesOf('HUMAN')).toEqual([]);
    expect(needsSubrace('ELF')).toBe(true);
    expect(needsSubrace('TIEFLING')).toBe(false);
    expect(needsSubrace('')).toBe(false);
  });

  it('asks the draconic ancestry only of the dragonborn', () => {
    expect(needsDraconicAncestry('DRAGONBORN')).toBe(true);
    expect(needsDraconicAncestry('HUMAN')).toBe(false);
  });

  it('offers the subclass of the class and the custom one', () => {
    expect(subclassesOf('WIZARD')).toEqual(['EVOCATION', 'CUSTOM']);
    expect(subclassesOf('BARBARIAN')).toEqual(['BERSERKER', 'CUSTOM']);
    expect(subclassesOf('')).toEqual([]);
  });

  it.each([
    ['CLERIC', 1],
    ['SORCERER', 1],
    ['WARLOCK', 1],
    ['DRUID', 2],
    ['WIZARD', 2],
    ['FIGHTER', 3],
    ['ROGUE', 3],
  ] as const)('gives the %s subclass from level %i', (characterClass, level) => {
    expect(subclassLevel(characterClass)).toBe(level);
  });

  it.each([
    ['ROGUE', 1, 2],
    ['ROGUE', 5, 2],
    ['ROGUE', 6, 4],
    ['BARD', 2, 0],
    ['BARD', 3, 2],
    ['BARD', 9, 2],
    ['BARD', 10, 4],
    ['FIGHTER', 20, 0],
    ['', 1, 0],
  ] as const)('allows %s at level %i %i skills with expertise', (characterClass, level, limit) => {
    expect(expertiseLimit(characterClass, level)).toBe(limit);
  });

  it.each([
    [1, -5],
    [8, -1],
    [9, -1],
    [10, 0],
    [11, 0],
    [15, 2],
    [20, 5],
  ])('gives score %i the modifier %i', (score, modifier) => {
    expect(abilityModifier(score)).toBe(modifier);
  });

  it('writes the modifier with its sign', () => {
    expect(formatModifier(3)).toBe('+3');
    expect(formatModifier(0)).toBe('0');
    expect(formatModifier(-2)).toBe('−2');
  });

  it('halves the max HP with exhaustion 4 or more', () => {
    expect(effectiveMaxHp(25, 3)).toBe(25);
    expect(effectiveMaxHp(25, 4)).toBe(12);
    expect(effectiveMaxHp(25, 6)).toBe(12);
  });
});
