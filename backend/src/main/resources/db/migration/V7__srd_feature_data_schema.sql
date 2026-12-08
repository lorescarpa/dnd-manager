-- Dati SRD dei privilegi automatizzati (docs/domain.md, "Privilegi automatizzati"): valori per
-- livello delle classi, tratti di razza, discendenze draconiche e armi da monaco.
-- I dati li inserisce V8__srd_feature_data.sql, generato da tools/srd-import; non si modificano a mano.

-- ---------------------------------------------------------------------------
-- Valori per livello di classi e sottoclassi
-- ---------------------------------------------------------------------------
-- Una riga per ogni livello in cui il valore cambia: il valore a un livello è quello della riga
-- con il livello più alto non superiore. Nessuna riga = valore 0 (il privilegio non c'è ancora).
-- value NULL = senza limite (es. usi dell'Ira al 20° livello).
-- Formato "lungo" (una riga per chiave) perché ogni classe ha chiavi diverse. La chiave primaria è
-- un id generato perché subclass può essere NULL e non può entrare in una PRIMARY KEY.
CREATE TABLE srd_class_level_values (
    id              integer      GENERATED ALWAYS AS IDENTITY,
    character_class varchar(20)  NOT NULL,
    subclass        varchar(20),
    value_key       varchar(50)  NOT NULL,
    level           integer      NOT NULL,
    value           integer,

    CONSTRAINT pk_srd_class_level_values PRIMARY KEY (id),
    CONSTRAINT uq_srd_class_level_values UNIQUE NULLS NOT DISTINCT (character_class, subclass, value_key, level),
    CONSTRAINT ck_srd_class_level_values_class CHECK (character_class IN (
        'BARBARIAN', 'BARD', 'CLERIC', 'DRUID', 'FIGHTER', 'MONK', 'PALADIN', 'RANGER',
        'ROGUE', 'SORCERER', 'WARLOCK', 'WIZARD')),
    CONSTRAINT ck_srd_class_level_values_subclass CHECK (subclass IN (
        'BERSERKER', 'LORE', 'LIFE', 'LAND', 'CHAMPION', 'OPEN_HAND', 'DEVOTION', 'HUNTER',
        'THIEF', 'DRACONIC', 'FIEND', 'EVOCATION')),
    CONSTRAINT ck_srd_class_level_values_key CHECK (value_key ~ '^[a-z0-9]+(_[a-z0-9]+)*$'),
    CONSTRAINT ck_srd_class_level_values_level CHECK (level BETWEEN 1 AND 20),
    CONSTRAINT ck_srd_class_level_values_value CHECK (value >= 0)
);

-- ---------------------------------------------------------------------------
-- Tratti di razza
-- ---------------------------------------------------------------------------
-- Le dieci varianti della discendenza draconica non sono tratti a sé: i loro dati sono in
-- srd_draconic_ancestries.
CREATE TABLE srd_traits (
    key         varchar(100) NOT NULL,
    name        varchar(100) NOT NULL,
    description text         NOT NULL,

    CONSTRAINT pk_srd_traits PRIMARY KEY (key)
);

-- Razze e sottorazze che hanno il tratto: ogni riga indica una razza oppure una sottorazza.
CREATE TABLE srd_trait_races (
    trait_key varchar(100) NOT NULL,
    race      varchar(20),
    subrace   varchar(30),

    CONSTRAINT uq_srd_trait_races UNIQUE NULLS NOT DISTINCT (trait_key, race, subrace),
    CONSTRAINT fk_srd_trait_races_trait FOREIGN KEY (trait_key) REFERENCES srd_traits (key),
    CONSTRAINT ck_srd_trait_races_one CHECK ((race IS NULL) <> (subrace IS NULL)),
    CONSTRAINT ck_srd_trait_races_race CHECK (race IN (
        'DRAGONBORN', 'DWARF', 'ELF', 'GNOME', 'HALF_ELF', 'HALFLING', 'HALF_ORC', 'HUMAN', 'TIEFLING')),
    CONSTRAINT ck_srd_trait_races_subrace CHECK (subrace IN (
        'HILL_DWARF', 'HIGH_ELF', 'LIGHTFOOT_HALFLING', 'ROCK_GNOME'))
);

-- Incantesimi tra cui scegliere per un tratto (trucchetto dell'alto elfo). Le scelte di
-- competenze e lingue dei tratti restano all'utente e non vengono importate.
CREATE TABLE srd_trait_spell_options (
    trait_key varchar(100) NOT NULL,
    spell_key varchar(100) NOT NULL,
    position  integer      NOT NULL,

    CONSTRAINT pk_srd_trait_spell_options PRIMARY KEY (trait_key, spell_key),
    CONSTRAINT fk_srd_trait_spell_options_trait FOREIGN KEY (trait_key) REFERENCES srd_traits (key),
    CONSTRAINT fk_srd_trait_spell_options_spell FOREIGN KEY (spell_key) REFERENCES srd_spells (key)
);

-- ---------------------------------------------------------------------------
-- Discendenze draconiche e Soffio
-- ---------------------------------------------------------------------------
-- Il tipo di danno è anche quello della resistenza del dragonborn.
CREATE TABLE srd_draconic_ancestries (
    ancestry     varchar(10) NOT NULL,
    damage_type  varchar(20) NOT NULL,
    area_shape   varchar(10) NOT NULL,
    area_size    integer     NOT NULL,
    save_ability varchar(3)  NOT NULL,

    CONSTRAINT pk_srd_draconic_ancestries PRIMARY KEY (ancestry),
    CONSTRAINT ck_srd_draconic_ancestries_ancestry CHECK (ancestry IN (
        'BLACK', 'BLUE', 'BRASS', 'BRONZE', 'COPPER', 'GOLD', 'GREEN', 'RED', 'SILVER', 'WHITE')),
    CONSTRAINT ck_srd_draconic_ancestries_damage_type CHECK (damage_type IN (
        'ACID', 'COLD', 'FIRE', 'LIGHTNING', 'POISON')),
    CONSTRAINT ck_srd_draconic_ancestries_area CHECK (area_shape IN ('CONE', 'LINE') AND area_size > 0),
    CONSTRAINT ck_srd_draconic_ancestries_save CHECK (save_ability IN ('DEX', 'CON'))
);

-- Dadi del Soffio dal livello del personaggio indicato (uguali per tutte le discendenze).
CREATE TABLE srd_breath_weapon_damage (
    min_level  integer    NOT NULL,
    dice_count integer    NOT NULL,
    die        varchar(3) NOT NULL,

    CONSTRAINT pk_srd_breath_weapon_damage PRIMARY KEY (min_level),
    CONSTRAINT ck_srd_breath_weapon_damage CHECK (
        min_level BETWEEN 1 AND 20 AND dice_count >= 1 AND die IN ('D4', 'D6', 'D8', 'D10', 'D12'))
);

-- ---------------------------------------------------------------------------
-- Armi da monaco (Arti marziali)
-- ---------------------------------------------------------------------------
-- Nel dataset è la proprietà "monk", che non è una proprietà SRD delle armi.
ALTER TABLE srd_weapons ADD COLUMN monk boolean NOT NULL DEFAULT false;
