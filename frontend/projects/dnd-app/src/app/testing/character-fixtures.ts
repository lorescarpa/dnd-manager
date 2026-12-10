import { CharacterSheet } from '../api';

/**
 * Sheet of a level 5 rogue, with one item of each list the form does not show. Only the fields
 * the pages read are filled: the computed values are left out.
 */
export function rogueSheet(overrides: Partial<CharacterSheet> = {}): CharacterSheet {
  return {
    id: '11111111-1111-1111-1111-111111111111',
    ownerId: '3f0b8a52-8d1c-4c1e-9a7e-1d2b3c4d5e6f',
    campaignId: null,
    name: 'Mira',
    race: 'HALFLING',
    subrace: 'LIGHTFOOT_HALFLING',
    draconicAncestry: null,
    characterClass: 'ROGUE',
    subclass: 'THIEF',
    customSubclassName: null,
    level: 5,
    alignment: 'CHAOTIC_GOOD',
    abilityScores: { STR: 8, DEX: 17, CON: 12, INT: 13, WIS: 10, CHA: 14 },
    savingThrowProficiencies: ['DEX', 'INT'],
    skillProficiencies: ['ACROBATICS', 'STEALTH', 'PERCEPTION'],
    skillExpertise: ['STEALTH'],
    featureChoices: [],
    armorClass: 14,
    armorWorn: 'LIGHT',
    shieldEquipped: false,
    speed: 25,
    maxHp: 33,
    currentHp: 20,
    temporaryHp: 0,
    inventory: [
      { id: 'a1111111-1111-1111-1111-111111111111', name: 'Corda', quantity: 1, notes: null },
    ],
    attacks: [
      {
        id: 'b1111111-1111-1111-1111-111111111111',
        name: 'Stocco',
        kind: 'MELEE',
        ability: 'DEX',
        proficient: true,
        damageDiceCount: 1,
        damageDie: 'D8',
        versatileDie: null,
        damageType: 'PIERCING',
        magicBonus: 0,
        properties: ['FINESSE'],
        normalRange: null,
        longRange: null,
        srdWeapon: 'rapier',
        notes: null,
      },
    ],
    spells: [],
    customFeatures: [
      {
        id: 'c1111111-1111-1111-1111-111111111111',
        name: 'Fortuna',
        source: null,
        minLevel: 1,
        actionCost: 'REACTION',
        maxUses: 1,
        recharge: 'LONG_REST',
        usesSpent: 1,
        description: null,
      },
    ],
    exhaustion: 0,
    version: 7,
    ...overrides,
  } as CharacterSheet;
}
