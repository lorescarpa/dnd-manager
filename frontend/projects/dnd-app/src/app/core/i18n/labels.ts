import {
  AbilityKey,
  ActionCost,
  Alignment,
  ArmorCategory,
  AttackKind,
  CastMethod,
  CharacterClass,
  Condition,
  DamageType,
  Die,
  DraconicAncestry,
  Race,
  Recharge,
  SkillKey,
  Subclass,
  Subrace,
  VitalStatus,
  WeaponProperty,
} from '../../api';

/*
 * Italian labels of the API codes, with the terms of the Italian edition of D&D 5e. Each map is a
 * Record over the generated type: a new value in docs/api.yaml stops the build until it has a
 * label here. The names of the SRD content (spells, features, weapons) stay as in the dataset.
 */

export const ABILITY_LABELS: Record<AbilityKey, string> = {
  STR: 'Forza',
  DEX: 'Destrezza',
  CON: 'Costituzione',
  INT: 'Intelligenza',
  WIS: 'Saggezza',
  CHA: 'Carisma',
};

export const ABILITY_SHORT_LABELS: Record<AbilityKey, string> = {
  STR: 'FOR',
  DEX: 'DES',
  CON: 'COS',
  INT: 'INT',
  WIS: 'SAG',
  CHA: 'CAR',
};

export const SKILL_LABELS: Record<SkillKey, string> = {
  ACROBATICS: 'Acrobazia',
  ANIMAL_HANDLING: 'Addestrare animali',
  ARCANA: 'Arcano',
  ATHLETICS: 'Atletica',
  DECEPTION: 'Inganno',
  HISTORY: 'Storia',
  INSIGHT: 'Intuizione',
  INTIMIDATION: 'Intimidire',
  INVESTIGATION: 'Indagare',
  MEDICINE: 'Medicina',
  NATURE: 'Natura',
  PERCEPTION: 'Percezione',
  PERFORMANCE: 'Intrattenere',
  PERSUASION: 'Persuasione',
  RELIGION: 'Religione',
  SLEIGHT_OF_HAND: 'Rapidità di mano',
  STEALTH: 'Furtività',
  SURVIVAL: 'Sopravvivenza',
};

export const RACE_LABELS: Record<Race, string> = {
  DRAGONBORN: 'Dragonide',
  DWARF: 'Nano',
  ELF: 'Elfo',
  GNOME: 'Gnomo',
  HALF_ELF: 'Mezzelfo',
  HALFLING: 'Halfling',
  HALF_ORC: 'Mezzorco',
  HUMAN: 'Umano',
  TIEFLING: 'Tiefling',
};

export const SUBRACE_LABELS: Record<Subrace, string> = {
  HILL_DWARF: 'Nano delle colline',
  HIGH_ELF: 'Alto elfo',
  LIGHTFOOT_HALFLING: 'Halfling piedelesto',
  ROCK_GNOME: 'Gnomo delle rocce',
};

export const DRACONIC_ANCESTRY_LABELS: Record<DraconicAncestry, string> = {
  BLACK: 'Nero',
  BLUE: 'Blu',
  BRASS: 'Ottone',
  BRONZE: 'Bronzo',
  COPPER: 'Rame',
  GOLD: 'Oro',
  GREEN: 'Verde',
  RED: 'Rosso',
  SILVER: 'Argento',
  WHITE: 'Bianco',
};

export const CLASS_LABELS: Record<CharacterClass, string> = {
  BARBARIAN: 'Barbaro',
  BARD: 'Bardo',
  CLERIC: 'Chierico',
  DRUID: 'Druido',
  FIGHTER: 'Guerriero',
  MONK: 'Monaco',
  PALADIN: 'Paladino',
  RANGER: 'Ranger',
  ROGUE: 'Ladro',
  SORCERER: 'Stregone',
  WARLOCK: 'Warlock',
  WIZARD: 'Mago',
};

export const SUBCLASS_LABELS: Record<Subclass, string> = {
  BERSERKER: 'Cammino del Berserker',
  LORE: 'Collegio della Sapienza',
  LIFE: 'Dominio della Vita',
  LAND: 'Circolo della Terra',
  CHAMPION: 'Campione',
  OPEN_HAND: 'Via della Mano Aperta',
  DEVOTION: 'Giuramento di Devozione',
  HUNTER: 'Cacciatore',
  THIEF: 'Furfante',
  DRACONIC: 'Discendenza Draconica',
  FIEND: "L'Immondo",
  EVOCATION: 'Scuola di Invocazione',
  CUSTOM: 'Personalizzata',
};

export const ALIGNMENT_LABELS: Record<Alignment, string> = {
  LAWFUL_GOOD: 'Legale buono',
  NEUTRAL_GOOD: 'Neutrale buono',
  CHAOTIC_GOOD: 'Caotico buono',
  LAWFUL_NEUTRAL: 'Legale neutrale',
  NEUTRAL: 'Neutrale',
  CHAOTIC_NEUTRAL: 'Caotico neutrale',
  LAWFUL_EVIL: 'Legale malvagio',
  NEUTRAL_EVIL: 'Neutrale malvagio',
  CHAOTIC_EVIL: 'Caotico malvagio',
};

export const ARMOR_CATEGORY_LABELS: Record<ArmorCategory, string> = {
  NONE: 'Nessuna',
  LIGHT: 'Leggera',
  MEDIUM: 'Media',
  HEAVY: 'Pesante',
};

export const ATTACK_KIND_LABELS: Record<AttackKind, string> = {
  MELEE: 'In mischia',
  RANGED: 'A distanza',
};

export const ACTION_COST_LABELS: Record<ActionCost, string> = {
  ACTION: 'Azione',
  BONUS_ACTION: 'Azione bonus',
  REACTION: 'Reazione',
  FREE: 'Gratuita',
  PASSIVE: 'Passiva',
};

export const RECHARGE_LABELS: Record<Recharge, string> = {
  SHORT_REST: 'Riposo breve',
  LONG_REST: 'Riposo lungo',
  NONE: 'Nessuna',
};

export const CAST_METHOD_LABELS: Record<CastMethod, string> = {
  CANTRIP: 'Trucchetto',
  SLOT: 'Slot incantesimo',
  PACT_SLOT: 'Slot del patto',
  MYSTIC_ARCANUM: 'Arcano mistico',
  RITUAL: 'Rituale',
  FEATURE: 'Privilegio',
};

export const CONDITION_LABELS: Record<Condition, string> = {
  BLINDED: 'Accecato',
  CHARMED: 'Affascinato',
  DEAFENED: 'Assordato',
  FRIGHTENED: 'Spaventato',
  GRAPPLED: 'Afferrato',
  INCAPACITATED: 'Incapacitato',
  INVISIBLE: 'Invisibile',
  PARALYZED: 'Paralizzato',
  PETRIFIED: 'Pietrificato',
  POISONED: 'Avvelenato',
  PRONE: 'Prono',
  RESTRAINED: 'Trattenuto',
  STUNNED: 'Stordito',
  UNCONSCIOUS: 'Privo di sensi',
};

export const DAMAGE_TYPE_LABELS: Record<DamageType, string> = {
  ACID: 'Acido',
  BLUDGEONING: 'Contundente',
  COLD: 'Freddo',
  FIRE: 'Fuoco',
  FORCE: 'Forza',
  LIGHTNING: 'Fulmine',
  NECROTIC: 'Necrotico',
  PIERCING: 'Perforante',
  POISON: 'Veleno',
  PSYCHIC: 'Psichico',
  RADIANT: 'Radioso',
  SLASHING: 'Tagliente',
  THUNDER: 'Tuono',
};

export const DIE_LABELS: Record<Die, string> = {
  D4: 'd4',
  D6: 'd6',
  D8: 'd8',
  D10: 'd10',
  D12: 'd12',
};

export const VITAL_STATUS_LABELS: Record<VitalStatus, string> = {
  CONSCIOUS: 'Cosciente',
  UNCONSCIOUS: 'Privo di sensi',
  STABLE: 'Stabile',
  DEAD: 'Morto',
};

export const WEAPON_PROPERTY_LABELS: Record<WeaponProperty, string> = {
  AMMUNITION: 'Munizioni',
  FINESSE: 'Accurata',
  HEAVY: 'Pesante',
  LIGHT: 'Leggera',
  LOADING: 'Ricarica',
  REACH: 'Portata',
  SPECIAL: 'Speciale',
  THROWN: 'Lancio',
  TWO_HANDED: 'A due mani',
  VERSATILE: 'Versatile',
};

/** Options for a select: the codes in the order of the API, with their labels. */
export function optionsOf<T extends string>(
  labels: Record<T, string>,
): { value: T; label: string }[] {
  return (Object.keys(labels) as T[]).map((value) => ({ value, label: labels[value] }));
}
