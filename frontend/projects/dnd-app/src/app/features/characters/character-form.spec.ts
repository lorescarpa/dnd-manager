import { Injector, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { form } from '@angular/forms/signals';
import { rogueSheet } from '../../testing/character-fixtures';
import {
  CharacterFormModel,
  FormMode,
  characterSchema,
  emptyCharacter,
  fieldOf,
  fromSheet,
  toCreateRequest,
  toUpdateRequest,
} from './character-form';

function validCharacter(changes: Partial<CharacterFormModel> = {}): CharacterFormModel {
  return {
    ...emptyCharacter(),
    name: 'Thorin',
    race: 'DWARF',
    subrace: 'HILL_DWARF',
    characterClass: 'FIGHTER',
    alignment: 'LAWFUL_GOOD',
    maxHp: 12,
    ...changes,
  };
}

function formOf(model: CharacterFormModel, mode: FormMode = 'create', exhaustion = 0) {
  const injector = TestBed.inject(Injector);
  const value = signal(model);
  const characterForm = form(
    value,
    characterSchema({ mode: () => mode, exhaustion: () => exhaustion }),
    { injector },
  );
  return { value, characterForm };
}

/** Messages of the field errors, by path: "subrace: Scegli la sottorazza." */
function errorsOf(model: CharacterFormModel, mode: FormMode = 'create', exhaustion = 0): string[] {
  const { characterForm } = formOf(model, mode, exhaustion);
  return characterForm()
    .errorSummary()
    .map((error) => error.message ?? error.kind);
}

describe('character form', () => {
  describe('schema', () => {
    it('accepts a complete character', () => {
      expect(errorsOf(validCharacter())).toEqual([]);
    });

    it('asks the required fields', () => {
      expect(errorsOf(emptyCharacter())).toEqual([
        'Inserisci il nome.',
        'Scegli la razza.',
        'Scegli la classe.',
        "Scegli l'allineamento.",
        'Inserisci i PF massimi.',
      ]);
    });

    it('asks the subrace only for the races that have one', () => {
      expect(errorsOf(validCharacter({ subrace: '' }))).toEqual(['Scegli la sottorazza.']);
      expect(errorsOf(validCharacter({ race: 'HUMAN', subrace: '' }))).toEqual([]);
      expect(errorsOf(validCharacter({ race: 'ELF', subrace: 'HILL_DWARF' }))).toEqual([
        'Non è una sottorazza della razza scelta.',
      ]);
    });

    it('asks the draconic ancestry of the dragonborn', () => {
      expect(errorsOf(validCharacter({ race: 'DRAGONBORN', subrace: '' }))).toEqual([
        'Scegli la discendenza draconica.',
      ]);
    });

    it('allows the subclass of the class from its level', () => {
      expect(errorsOf(validCharacter({ subclass: 'CHAMPION', level: 2 }))).toEqual([
        'La classe ottiene la sottoclasse al 3° livello.',
      ]);
      expect(errorsOf(validCharacter({ subclass: 'CHAMPION', level: 3 }))).toEqual([]);
      expect(errorsOf(validCharacter({ subclass: 'EVOCATION', level: 3 }))).toEqual([
        'Non è una sottoclasse della classe scelta.',
      ]);
      expect(errorsOf(validCharacter({ subclass: 'CUSTOM', level: 3 }))).toEqual([
        'Inserisci il nome della sottoclasse.',
      ]);
    });

    it('keeps the numbers whole and within the limits of the API', () => {
      const scores = { ...emptyCharacter().abilityScores, STR: 21, DEX: 0 };
      expect(
        errorsOf(validCharacter({ level: 2.5, abilityScores: scores, armorClass: 31 })),
      ).toEqual(['Inserisci un numero intero.', 'Al massimo 20.', 'Almeno 1.', 'Al massimo 30.']);
    });

    it('limits the skills with expertise, counting only the proficient ones', () => {
      const rogue = validCharacter({ characterClass: 'ROGUE' });
      const three = {
        ...rogue,
        skills: { ...rogue.skills, STEALTH: true, ACROBATICS: true, ARCANA: true },
        expertise: { ...rogue.expertise, STEALTH: true, ACROBATICS: true, ARCANA: true },
      };
      expect(errorsOf(three)).toEqual(['Al massimo 2 abilità con maestria.']);
      expect(errorsOf({ ...three, skills: { ...three.skills, ARCANA: false } })).toEqual([]);
    });

    it('keeps the current HP within the max, halved with exhaustion 4', () => {
      expect(errorsOf(validCharacter({ currentHp: 13 }))).toEqual([
        'Non possono superare i PF massimi.',
      ]);
      expect(errorsOf(validCharacter({ speed: 25, currentHp: 7 }), 'edit', 4)).toEqual([
        'Con indebolimento 4 o più, al massimo metà dei PF massimi.',
      ]);
    });

    it('lets speed and current HP empty only on creation', () => {
      expect(errorsOf(validCharacter({ speed: null, currentHp: null }), 'create')).toEqual([]);
      expect(errorsOf(validCharacter({ speed: null, currentHp: null }), 'edit')).toEqual([
        'Inserisci la velocità.',
        'Inserisci i PF attuali.',
      ]);
    });
  });

  describe('requests', () => {
    it('leaves the defaults of the API to the empty fields on creation', () => {
      expect(toCreateRequest(validCharacter())).toEqual({
        name: 'Thorin',
        race: 'DWARF',
        subrace: 'HILL_DWARF',
        draconicAncestry: undefined,
        characterClass: 'FIGHTER',
        subclass: undefined,
        customSubclassName: undefined,
        level: 1,
        alignment: 'LAWFUL_GOOD',
        abilityScores: { STR: 10, DEX: 10, CON: 10, INT: 10, WIS: 10, CHA: 10 },
        savingThrowProficiencies: [],
        skillProficiencies: [],
        skillExpertise: [],
        armorClass: 10,
        armorWorn: 'NONE',
        shieldEquipped: false,
        speed: undefined,
        maxHp: 12,
        currentHp: undefined,
        temporaryHp: 0,
      });
    });

    it('drops the fields that the race or the class exclude', () => {
      const request = toCreateRequest(
        validCharacter({
          race: 'HUMAN',
          subrace: 'HILL_DWARF',
          draconicAncestry: 'RED',
          subclass: 'CHAMPION',
          customSubclassName: 'Vecchio nome',
          expertise: { ...emptyCharacter().expertise, STEALTH: true },
          skills: { ...emptyCharacter().skills, STEALTH: true },
        }),
      );

      expect(request.subrace).toBeUndefined();
      expect(request.draconicAncestry).toBeUndefined();
      expect(request.customSubclassName).toBeUndefined();
      expect(request.skillExpertise).toEqual([]);
    });

    it('sends back the sheet as it was read, with the lists the form does not show', () => {
      const sheet = rogueSheet({
        spells: [
          {
            spell: 'mage-hand',
            name: 'Mage Hand',
            level: 0,
            prepared: false,
            alwaysPrepared: false,
          },
          { spell: 'bless', name: 'Bless', level: 1, prepared: true, alwaysPrepared: true },
        ],
        featureChoices: [{ feature: 'fighting-style', option: 'archery' }],
      });

      expect(toUpdateRequest(fromSheet(sheet), sheet)).toEqual({
        name: 'Mira',
        race: 'HALFLING',
        subrace: 'LIGHTFOOT_HALFLING',
        draconicAncestry: undefined,
        characterClass: 'ROGUE',
        subclass: 'THIEF',
        customSubclassName: undefined,
        level: 5,
        alignment: 'CHAOTIC_GOOD',
        abilityScores: { STR: 8, DEX: 17, CON: 12, INT: 13, WIS: 10, CHA: 14 },
        savingThrowProficiencies: ['DEX', 'INT'],
        skillProficiencies: ['ACROBATICS', 'PERCEPTION', 'STEALTH'],
        skillExpertise: ['STEALTH'],
        featureChoices: [{ feature: 'fighting-style', option: 'archery' }],
        armorClass: 14,
        armorWorn: 'LIGHT',
        shieldEquipped: false,
        speed: 25,
        maxHp: 33,
        currentHp: 20,
        temporaryHp: 0,
        inventory: [{ name: 'Corda', quantity: 1, notes: undefined }],
        attacks: [
          {
            name: 'Stocco',
            kind: 'MELEE',
            ability: 'DEX',
            proficient: true,
            damageDiceCount: 1,
            damageDie: 'D8',
            versatileDie: undefined,
            damageType: 'PIERCING',
            magicBonus: 0,
            properties: ['FINESSE'],
            normalRange: undefined,
            longRange: undefined,
            srdWeapon: 'rapier',
            notes: undefined,
          },
        ],
        spells: [{ spell: 'mage-hand', prepared: false }],
        customFeatures: [
          {
            id: 'c1111111-1111-1111-1111-111111111111',
            name: 'Fortuna',
            source: undefined,
            minLevel: 1,
            actionCost: 'REACTION',
            maxUses: 1,
            recharge: 'LONG_REST',
            description: undefined,
          },
        ],
        version: 7,
      });
    });

    it('serializes the proficiencies as JSON arrays', () => {
      const sheet = rogueSheet();
      const json = JSON.parse(JSON.stringify(toUpdateRequest(fromSheet(sheet), sheet)));

      expect(json.savingThrowProficiencies).toEqual(['DEX', 'INT']);
      expect(json.attacks[0].properties).toEqual(['FINESSE']);
    });
  });

  describe('fieldOf', () => {
    it('finds the field of a path of the API', () => {
      const { characterForm } = formOf(validCharacter());

      expect(fieldOf(characterForm, 'currentHp')).toBe(characterForm.currentHp);
      expect(fieldOf(characterForm, 'abilityScores.STR')).toBe(characterForm.abilityScores.STR);
      expect(fieldOf(characterForm, 'skillExpertise')).toBe(characterForm.expertise);
      expect(fieldOf(characterForm, 'spells[1].spell')).toBeNull();
      expect(fieldOf(characterForm, 'version')).toBeNull();
    });
  });
});
