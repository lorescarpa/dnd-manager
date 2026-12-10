import {
  FieldTree,
  SchemaPath,
  SchemaPathTree,
  max,
  maxLength,
  min,
  required,
  validate,
} from '@angular/forms/signals';
import {
  AbilityKey,
  Alignment,
  ArmorCategory,
  CharacterClass,
  CharacterCreateRequest,
  CharacterFields,
  CharacterSheet,
  CharacterUpdateRequest,
  DraconicAncestry,
  Race,
  SkillKey,
  Subclass,
  Subrace,
} from '../../api';
import {
  ABILITIES,
  SKILLS,
  effectiveMaxHp,
  expertiseLimit,
  needsDraconicAncestry,
  needsSubrace,
  subclassLevel,
  subclassesOf,
  subracesOf,
} from './character-rules';

/*
 * Model of the character form and its conversions. The select fields hold the API code or ''
 * (no choice); the number fields hold null while empty; the proficiencies are one flag per code.
 */

export interface CharacterFormModel {
  name: string;
  race: string;
  subrace: string;
  draconicAncestry: string;
  characterClass: string;
  subclass: string;
  customSubclassName: string;
  level: number | null;
  alignment: string;
  abilityScores: Record<AbilityKey, number | null>;
  savingThrows: Record<AbilityKey, boolean>;
  skills: Record<SkillKey, boolean>;
  expertise: Record<SkillKey, boolean>;
  armorClass: number | null;
  armorWorn: string;
  shieldEquipped: boolean;
  speed: number | null;
  maxHp: number | null;
  currentHp: number | null;
  temporaryHp: number | null;
}

export type FormMode = 'create' | 'edit';

/** Limits of CharacterFields in docs/api.yaml. */
const NAME_MAX = 50;
const LEVEL_MAX = 20;
const SCORE_MAX = 20;
const ARMOR_CLASS_MAX = 30;
const SPEED_MAX = 120;

export function emptyCharacter(): CharacterFormModel {
  return {
    name: '',
    race: '',
    subrace: '',
    draconicAncestry: '',
    characterClass: '',
    subclass: '',
    customSubclassName: '',
    level: 1,
    alignment: '',
    abilityScores: flags(ABILITIES, () => 10),
    savingThrows: flags(ABILITIES, () => false),
    skills: flags(SKILLS, () => false),
    expertise: flags(SKILLS, () => false),
    armorClass: 10,
    armorWorn: 'NONE',
    shieldEquipped: false,
    speed: null,
    maxHp: null,
    currentHp: null,
    temporaryHp: 0,
  };
}

export function fromSheet(sheet: CharacterSheet): CharacterFormModel {
  return {
    name: sheet.name,
    race: sheet.race,
    subrace: sheet.subrace ?? '',
    draconicAncestry: sheet.draconicAncestry ?? '',
    characterClass: sheet.characterClass,
    subclass: sheet.subclass ?? '',
    customSubclassName: sheet.customSubclassName ?? '',
    level: sheet.level,
    alignment: sheet.alignment,
    abilityScores: { ...sheet.abilityScores },
    savingThrows: flags(ABILITIES, (key) => sheet.savingThrowProficiencies.includes(key)),
    skills: flags(SKILLS, (key) => sheet.skillProficiencies.includes(key)),
    expertise: flags(SKILLS, (key) => sheet.skillExpertise.includes(key)),
    armorClass: sheet.armorClass,
    armorWorn: sheet.armorWorn,
    shieldEquipped: sheet.shieldEquipped,
    speed: sheet.speed,
    maxHp: sheet.maxHp,
    currentHp: sheet.currentHp,
    temporaryHp: sheet.temporaryHp,
  };
}

/** Skills with expertise that count: only the proficient ones, and only for rogue and bard. */
export function chosenExpertise(model: CharacterFormModel): SkillKey[] {
  if (expertiseLimit(model.characterClass as CharacterClass | '', model.level ?? 1) === 0) {
    return [];
  }
  return SKILLS.filter((skill) => model.expertise[skill] && model.skills[skill]);
}

/** The fields of the form, for a valid model; the fields the race or class exclude are left out. */
function toFields(model: CharacterFormModel) {
  const race = model.race as Race;
  const subclass = model.subclass as Subclass | '';
  return {
    name: model.name,
    race,
    subrace: needsSubrace(race) ? (model.subrace as Subrace) : undefined,
    draconicAncestry: needsDraconicAncestry(race)
      ? (model.draconicAncestry as DraconicAncestry)
      : undefined,
    characterClass: model.characterClass as CharacterClass,
    subclass: subclass === '' ? undefined : subclass,
    customSubclassName: subclass === 'CUSTOM' ? model.customSubclassName : undefined,
    level: model.level!,
    alignment: model.alignment as Alignment,
    abilityScores: flags(ABILITIES, (key) => model.abilityScores[key]!),
    savingThrowProficiencies: ABILITIES.filter((key) => model.savingThrows[key]),
    skillProficiencies: SKILLS.filter((key) => model.skills[key]),
    skillExpertise: chosenExpertise(model),
    armorClass: model.armorClass!,
    armorWorn: model.armorWorn as ArmorCategory,
    shieldEquipped: model.shieldEquipped,
    maxHp: model.maxHp!,
    temporaryHp: model.temporaryHp ?? 0,
  } satisfies CharacterFields;
}

/** Empty speed and current HP take the defaults of the API: the race speed and the max HP. */
export function toCreateRequest(model: CharacterFormModel): CharacterCreateRequest {
  return {
    ...toFields(model),
    speed: model.speed ?? undefined,
    currentHp: model.currentHp ?? undefined,
  };
}

/** The PUT replaces everything: the lists this form does not show go back as they were read. */
export function toUpdateRequest(
  model: CharacterFormModel,
  sheet: CharacterSheet,
): CharacterUpdateRequest {
  return {
    ...toFields(model),
    speed: model.speed!,
    currentHp: model.currentHp!,
    featureChoices: sheet.featureChoices,
    inventory: sheet.inventory.map((item) => ({
      name: item.name,
      quantity: item.quantity,
      notes: item.notes ?? undefined,
    })),
    attacks: sheet.attacks.map(({ id: _id, ...attack }) => ({
      ...attack,
      versatileDie: attack.versatileDie ?? undefined,
      normalRange: attack.normalRange ?? undefined,
      longRange: attack.longRange ?? undefined,
      srdWeapon: attack.srdWeapon ?? undefined,
      notes: attack.notes ?? undefined,
    })),
    spells: sheet.spells
      .filter((spell) => !spell.alwaysPrepared)
      .map((spell) => ({ spell: spell.spell, prepared: spell.prepared })),
    customFeatures: sheet.customFeatures.map((feature) => ({
      id: feature.id,
      name: feature.name,
      source: feature.source ?? undefined,
      minLevel: feature.minLevel,
      actionCost: feature.actionCost,
      maxUses: feature.maxUses ?? undefined,
      recharge: feature.recharge ?? undefined,
      description: feature.description ?? undefined,
    })),
    version: sheet.version,
  };
}

export interface SchemaOptions {
  /** Read when validating: the page knows it only once the route inputs are set. */
  mode: () => FormMode;
  /** Exhaustion level of the character: from 4 the current HP stop at half the max. */
  exhaustion: () => number;
}

/** Validation of the form: the limits of api.yaml and the simple rules across the fields. */
export function characterSchema({ mode, exhaustion }: SchemaOptions) {
  return (path: SchemaPathTree<CharacterFormModel>) => {
    required(path.name, { message: 'Inserisci il nome.' });
    maxLength(path.name, NAME_MAX, { message: `Al massimo ${NAME_MAX} caratteri.` });

    required(path.race, { message: 'Scegli la razza.' });
    required(path.subrace, {
      message: 'Scegli la sottorazza.',
      when: ({ valueOf }) => needsSubrace(valueOf(path.race) as Race),
    });
    validate(path.subrace, ({ value, valueOf }) => {
      const race = valueOf(path.race) as Race;
      return needsSubrace(race) && value() !== '' && !subracesOf(race).includes(value() as Subrace)
        ? { kind: 'subrace', message: 'Non è una sottorazza della razza scelta.' }
        : undefined;
    });
    required(path.draconicAncestry, {
      message: 'Scegli la discendenza draconica.',
      when: ({ valueOf }) => needsDraconicAncestry(valueOf(path.race) as Race),
    });

    required(path.characterClass, { message: 'Scegli la classe.' });
    validate(path.subclass, ({ value, valueOf }) => {
      const characterClass = valueOf(path.characterClass) as CharacterClass | '';
      const subclass = value() as Subclass | '';
      if (subclass === '' || characterClass === '') {
        return undefined;
      }
      if (!subclassesOf(characterClass).includes(subclass)) {
        return { kind: 'subclass', message: 'Non è una sottoclasse della classe scelta.' };
      }
      const from = subclassLevel(characterClass);
      return (valueOf(path.level) ?? 0) < from
        ? {
            kind: 'subclassLevel',
            message: `La classe ottiene la sottoclasse al ${from}° livello.`,
          }
        : undefined;
    });
    required(path.customSubclassName, {
      message: 'Inserisci il nome della sottoclasse.',
      when: ({ valueOf }) => valueOf(path.subclass) === 'CUSTOM',
    });
    maxLength(path.customSubclassName, NAME_MAX, {
      message: `Al massimo ${NAME_MAX} caratteri.`,
    });

    wholeNumber(path.level, 'il livello', 1, LEVEL_MAX);
    required(path.alignment, { message: "Scegli l'allineamento." });

    for (const ability of ABILITIES) {
      wholeNumber(path.abilityScores[ability], 'il punteggio', 1, SCORE_MAX);
    }

    validate(path.expertise, ({ valueOf }) => {
      const model = valueOf(path);
      const limit = expertiseLimit(model.characterClass as CharacterClass | '', model.level ?? 1);
      return chosenExpertise(model).length > limit
        ? { kind: 'expertiseLimit', message: `Al massimo ${limit} abilità con maestria.` }
        : undefined;
    });

    wholeNumber(path.armorClass, 'la classe armatura', 1, ARMOR_CLASS_MAX);
    required(path.armorWorn, { message: "Scegli l'armatura indossata." });
    // On creation an empty speed or current HP takes the default of the API.
    const editing = () => mode() === 'edit';
    wholeNumber(path.speed, 'la velocità', 0, SPEED_MAX, editing);
    wholeNumber(path.maxHp, 'i PF massimi', 1);
    wholeNumber(path.currentHp, 'i PF attuali', 0, undefined, editing);
    max(
      path.currentHp,
      ({ valueOf }) => {
        const maxHp = valueOf(path.maxHp);
        return maxHp === null ? undefined : effectiveMaxHp(maxHp, exhaustion());
      },
      {
        message: () =>
          exhaustion() >= 4
            ? 'Con indebolimento 4 o più, al massimo metà dei PF massimi.'
            : 'Non possono superare i PF massimi.',
      },
    );
    wholeNumber(path.temporaryHp, 'i PF temporanei', 0);
  };
}

/** Required (unless optional) whole number within the limits of the API. */
function wholeNumber(
  path: SchemaPath<number | null>,
  what: string,
  minimum: number,
  maximum?: number,
  isRequired: () => boolean = () => true,
): void {
  required(path, { message: `Inserisci ${what}.`, when: isRequired });
  min(path, minimum, { message: `Almeno ${minimum}.` });
  if (maximum !== undefined) {
    max(path, maximum, { message: `Al massimo ${maximum}.` });
  }
  validate(path, ({ value }) => {
    const number = value();
    return number !== null && !Number.isInteger(number)
      ? { kind: 'integer', message: 'Inserisci un numero intero.' }
      : undefined;
  });
}

/** Field of the form for a field path of a 400 (e.g. `abilityScores.STR`); null if not shown. */
export function fieldOf(
  form: FieldTree<CharacterFormModel>,
  path: string,
): FieldTree<unknown> | null {
  const [head, child] = path.split('.');
  switch (head) {
    case 'savingThrowProficiencies':
      return form.savingThrows;
    case 'skillProficiencies':
      return form.skills;
    case 'skillExpertise':
      return form.expertise;
    case 'abilityScores':
      return isAbility(child) ? form.abilityScores[child] : form.abilityScores;
    case 'name':
    case 'race':
    case 'subrace':
    case 'draconicAncestry':
    case 'characterClass':
    case 'subclass':
    case 'customSubclassName':
    case 'level':
    case 'alignment':
    case 'armorClass':
    case 'armorWorn':
    case 'shieldEquipped':
    case 'speed':
    case 'maxHp':
    case 'currentHp':
    case 'temporaryHp':
      return form[head] as FieldTree<unknown>;
    default:
      return null;
  }
}

function isAbility(value: string | undefined): value is AbilityKey {
  return ABILITIES.includes(value as AbilityKey);
}

function flags<K extends string, V>(keys: readonly K[], value: (key: K) => V): Record<K, V> {
  return Object.fromEntries(keys.map((key) => [key, value(key)])) as Record<K, V>;
}
