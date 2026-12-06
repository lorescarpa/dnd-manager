-- Catalogo SRD 5.1 in sola lettura (docs/domain.md, "Dati di riferimento SRD").
-- I dati li inserisce V4__srd_data.sql, generato da tools/srd-import; non si modificano a mano.
-- Le chiavi sono quelle del dataset (es. 'fire-bolt'); gli enum hanno i nomi di api.yaml.

-- ---------------------------------------------------------------------------
-- Incantesimi
-- ---------------------------------------------------------------------------
CREATE TABLE srd_spells (
    key                varchar(100) NOT NULL,
    name               varchar(100) NOT NULL,
    level              integer      NOT NULL,
    school             varchar(30)  NOT NULL,
    casting_time       varchar(50)  NOT NULL,
    spell_range        varchar(50)  NOT NULL, -- "range" è una parola chiave SQL
    component_verbal   boolean      NOT NULL,
    component_somatic  boolean      NOT NULL,
    component_material boolean      NOT NULL,
    material           text,
    duration           varchar(50)  NOT NULL,
    ritual             boolean      NOT NULL,
    concentration      boolean      NOT NULL,
    description        text         NOT NULL,
    higher_level       text,
    attack_kind        varchar(10),
    save_ability       varchar(3),

    CONSTRAINT pk_srd_spells PRIMARY KEY (key),
    CONSTRAINT ck_srd_spells_level CHECK (level BETWEEN 0 AND 9),
    CONSTRAINT ck_srd_spells_attack_kind CHECK (attack_kind IN ('MELEE', 'RANGED')),
    CONSTRAINT ck_srd_spells_save_ability CHECK (save_ability IN ('STR', 'DEX', 'CON', 'INT', 'WIS', 'CHA')),
    CONSTRAINT ck_srd_spells_material CHECK (material IS NULL OR component_material)
);

-- Liste di classe dell'incantesimo.
CREATE TABLE srd_spell_classes (
    spell_key       varchar(100) NOT NULL,
    character_class varchar(20)  NOT NULL,

    CONSTRAINT pk_srd_spell_classes PRIMARY KEY (spell_key, character_class),
    CONSTRAINT fk_srd_spell_classes_spell FOREIGN KEY (spell_key) REFERENCES srd_spells (key),
    CONSTRAINT ck_srd_spell_classes_class CHECK (character_class IN (
        'BARBARIAN', 'BARD', 'CLERIC', 'DRUID', 'FIGHTER', 'MONK', 'PALADIN', 'RANGER',
        'ROGUE', 'SORCERER', 'WARLOCK', 'WIZARD'))
);

-- Sottoclassi che aggiungono l'incantesimo alla lista (elenco ampliato, sempre preparato o
-- Segreti magici aggiuntivi): è l'elenco mostrato in SpellSummary.subclasses.
CREATE TABLE srd_spell_subclasses (
    spell_key varchar(100) NOT NULL,
    subclass  varchar(20)  NOT NULL,

    CONSTRAINT pk_srd_spell_subclasses PRIMARY KEY (spell_key, subclass),
    CONSTRAINT fk_srd_spell_subclasses_spell FOREIGN KEY (spell_key) REFERENCES srd_spells (key),
    CONSTRAINT ck_srd_spell_subclasses_subclass CHECK (subclass IN (
        'BERSERKER', 'LORE', 'LIFE', 'LAND', 'CHAMPION', 'OPEN_HAND', 'DEVOTION', 'HUNTER',
        'THIEF', 'DRACONIC', 'FIEND', 'EVOCATION'))
);

-- Dadi di danno e di cura per livello. scaling SLOT: livello dello slot usato; CHARACTER: livello
-- del personaggio (trucchetti). position separa le voci di danno di tipo diverso (Flame Strike).
-- adds_modifier: al risultato si somma il modificatore da incantatore ("1d8 + MOD").
CREATE TABLE srd_spell_dice (
    spell_key     varchar(100) NOT NULL,
    effect        varchar(10)  NOT NULL,
    position      integer      NOT NULL,
    damage_type   varchar(20),
    scaling       varchar(10)  NOT NULL,
    level         integer      NOT NULL,
    dice_count    integer      NOT NULL,
    die           varchar(3),
    bonus         integer      NOT NULL,
    adds_modifier boolean      NOT NULL,

    CONSTRAINT pk_srd_spell_dice PRIMARY KEY (spell_key, effect, position, level),
    CONSTRAINT fk_srd_spell_dice_spell FOREIGN KEY (spell_key) REFERENCES srd_spells (key),
    CONSTRAINT ck_srd_spell_dice_effect CHECK (effect IN ('DAMAGE', 'HEALING')),
    CONSTRAINT ck_srd_spell_dice_scaling CHECK (scaling IN ('SLOT', 'CHARACTER')),
    CONSTRAINT ck_srd_spell_dice_level CHECK (level BETWEEN 1 AND 20),
    CONSTRAINT ck_srd_spell_dice_dice CHECK (
        dice_count >= 0 AND (dice_count = 0) = (die IS NULL) AND
        (die IS NULL OR die IN ('D4', 'D6', 'D8', 'D10', 'D12'))),
    CONSTRAINT ck_srd_spell_dice_damage_type CHECK (CASE effect
        WHEN 'HEALING' THEN damage_type IS NULL
        ELSE damage_type IS NULL OR damage_type IN (
            'ACID', 'BLUDGEONING', 'COLD', 'FIRE', 'FORCE', 'LIGHTNING', 'NECROTIC',
            'PIERCING', 'POISON', 'PSYCHIC', 'RADIANT', 'SLASHING', 'THUNDER')
    END)
);

-- ---------------------------------------------------------------------------
-- Privilegi di classe e sottoclasse
-- ---------------------------------------------------------------------------
-- parent_key: il privilegio è un'opzione di un altro (es. uno stile di combattimento).
CREATE TABLE srd_features (
    key             varchar(100) NOT NULL,
    name            varchar(100) NOT NULL,
    character_class varchar(20)  NOT NULL,
    subclass        varchar(20),
    level           integer      NOT NULL,
    description     text         NOT NULL,
    parent_key      varchar(100),

    CONSTRAINT pk_srd_features PRIMARY KEY (key),
    CONSTRAINT fk_srd_features_parent FOREIGN KEY (parent_key) REFERENCES srd_features (key),
    CONSTRAINT ck_srd_features_class CHECK (character_class IN (
        'BARBARIAN', 'BARD', 'CLERIC', 'DRUID', 'FIGHTER', 'MONK', 'PALADIN', 'RANGER',
        'ROGUE', 'SORCERER', 'WARLOCK', 'WIZARD')),
    CONSTRAINT ck_srd_features_subclass CHECK (subclass IN (
        'BERSERKER', 'LORE', 'LIFE', 'LAND', 'CHAMPION', 'OPEN_HAND', 'DEVOTION', 'HUNTER',
        'THIEF', 'DRACONIC', 'FIEND', 'EVOCATION')),
    CONSTRAINT ck_srd_features_level CHECK (level BETWEEN 1 AND 20)
);

CREATE INDEX ix_srd_features_class ON srd_features (character_class);

-- Numero di scelte ammesse a partire da ciascun livello (solo per i privilegi con scelte).
CREATE TABLE srd_feature_choice_counts (
    feature_key varchar(100) NOT NULL,
    level       integer      NOT NULL,
    count       integer      NOT NULL,

    CONSTRAINT pk_srd_feature_choice_counts PRIMARY KEY (feature_key, level),
    CONSTRAINT fk_srd_feature_choice_counts_feature FOREIGN KEY (feature_key) REFERENCES srd_features (key),
    CONSTRAINT ck_srd_feature_choice_counts CHECK (level BETWEEN 1 AND 20 AND count >= 1)
);

-- Opzioni di un privilegio con scelte. Possono essere privilegi (stili di combattimento,
-- suppliche) o semplici valori (tipi di nemico prescelto): per questo option_key non è una FK.
-- Prerequisiti dell'opzione (es. suppliche): livello minimo, privilegio o incantesimo richiesto.
CREATE TABLE srd_feature_options (
    feature_key      varchar(100) NOT NULL,
    option_key       varchar(100) NOT NULL,
    position         integer      NOT NULL,
    name             varchar(100) NOT NULL,
    description      text         NOT NULL,
    min_level        integer,
    required_feature varchar(100),
    required_spell   varchar(100),

    CONSTRAINT pk_srd_feature_options PRIMARY KEY (feature_key, option_key),
    CONSTRAINT fk_srd_feature_options_feature FOREIGN KEY (feature_key) REFERENCES srd_features (key),
    CONSTRAINT fk_srd_feature_options_required_feature
        FOREIGN KEY (required_feature) REFERENCES srd_features (key),
    CONSTRAINT fk_srd_feature_options_required_spell FOREIGN KEY (required_spell) REFERENCES srd_spells (key),
    CONSTRAINT ck_srd_feature_options_min_level CHECK (min_level BETWEEN 1 AND 20)
);

-- Incantesimi concessi dalla sottoclasse (es. incantesimi di dominio), con i prerequisiti: il
-- livello di classe e, per il Circolo della Terra, il terreno scelto (un'opzione di privilegio).
-- UNIQUE NULLS NOT DISTINCT: due righe senza privilegio richiesto contano come duplicate.
CREATE TABLE srd_subclass_spells (
    subclass         varchar(20)  NOT NULL,
    spell_key        varchar(100) NOT NULL,
    min_level        integer      NOT NULL,
    required_feature varchar(100),

    CONSTRAINT uq_srd_subclass_spells UNIQUE NULLS NOT DISTINCT (subclass, spell_key, required_feature),
    CONSTRAINT fk_srd_subclass_spells_spell FOREIGN KEY (spell_key) REFERENCES srd_spells (key),
    CONSTRAINT fk_srd_subclass_spells_feature FOREIGN KEY (required_feature) REFERENCES srd_features (key),
    CONSTRAINT ck_srd_subclass_spells_subclass CHECK (subclass IN (
        'BERSERKER', 'LORE', 'LIFE', 'LAND', 'CHAMPION', 'OPEN_HAND', 'DEVOTION', 'HUNTER',
        'THIEF', 'DRACONIC', 'FIEND', 'EVOCATION')),
    CONSTRAINT ck_srd_subclass_spells_min_level CHECK (min_level BETWEEN 1 AND 20)
);

-- ---------------------------------------------------------------------------
-- Tabelle da incantatore per classe e livello
-- ---------------------------------------------------------------------------
-- Solo per le classi che lanciano incantesimi. NULL = la classe non ha quel limite (es. i
-- preparatori non hanno spells_known). Per il warlock gli slot sono quelli del patto, tutti nella
-- colonna del loro livello.
CREATE TABLE srd_class_spellcasting (
    character_class varchar(20) NOT NULL,
    level           integer     NOT NULL,
    cantrips_known  integer,
    spells_known    integer,
    slots_level_1   integer     NOT NULL,
    slots_level_2   integer     NOT NULL,
    slots_level_3   integer     NOT NULL,
    slots_level_4   integer     NOT NULL,
    slots_level_5   integer     NOT NULL,
    slots_level_6   integer     NOT NULL,
    slots_level_7   integer     NOT NULL,
    slots_level_8   integer     NOT NULL,
    slots_level_9   integer     NOT NULL,

    CONSTRAINT pk_srd_class_spellcasting PRIMARY KEY (character_class, level),
    CONSTRAINT ck_srd_class_spellcasting_class CHECK (character_class IN (
        'BARD', 'CLERIC', 'DRUID', 'PALADIN', 'RANGER', 'SORCERER', 'WARLOCK', 'WIZARD')),
    CONSTRAINT ck_srd_class_spellcasting_level CHECK (level BETWEEN 1 AND 20)
);

-- ---------------------------------------------------------------------------
-- Armi
-- ---------------------------------------------------------------------------
-- Gittata solo per le armi a distanza e da lancio; null per le armi da mischia.
CREATE TABLE srd_weapons (
    key               varchar(100) NOT NULL,
    name              varchar(50)  NOT NULL,
    category          varchar(10)  NOT NULL,
    kind              varchar(10)  NOT NULL,
    damage_dice_count integer      NOT NULL,
    damage_die        varchar(3)   NOT NULL,
    versatile_die     varchar(3),
    damage_type       varchar(20)  NOT NULL,
    normal_range      integer,
    long_range        integer,

    CONSTRAINT pk_srd_weapons PRIMARY KEY (key),
    CONSTRAINT ck_srd_weapons_category CHECK (category IN ('SIMPLE', 'MARTIAL')),
    CONSTRAINT ck_srd_weapons_kind CHECK (kind IN ('MELEE', 'RANGED')),
    CONSTRAINT ck_srd_weapons_dice CHECK (
        damage_dice_count >= 1 AND damage_die IN ('D4', 'D6', 'D8', 'D10', 'D12') AND
        (versatile_die IS NULL OR versatile_die IN ('D4', 'D6', 'D8', 'D10', 'D12'))),
    CONSTRAINT ck_srd_weapons_damage_type CHECK (damage_type IN ('BLUDGEONING', 'PIERCING', 'SLASHING')),
    CONSTRAINT ck_srd_weapons_ranges CHECK (
        (normal_range IS NULL) = (long_range IS NULL) AND
        (long_range IS NULL OR long_range >= normal_range))
);

CREATE TABLE srd_weapon_properties (
    weapon_key varchar(100) NOT NULL,
    property   varchar(20)  NOT NULL,

    CONSTRAINT pk_srd_weapon_properties PRIMARY KEY (weapon_key, property),
    CONSTRAINT fk_srd_weapon_properties_weapon FOREIGN KEY (weapon_key) REFERENCES srd_weapons (key),
    CONSTRAINT ck_srd_weapon_properties_property CHECK (property IN (
        'AMMUNITION', 'FINESSE', 'HEAVY', 'LIGHT', 'LOADING', 'REACH', 'SPECIAL',
        'THROWN', 'TWO_HANDED', 'VERSATILE'))
);
