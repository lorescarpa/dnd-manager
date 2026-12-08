-- Scheda per l'assistente al combattimento (docs/domain.md, docs/decisions.md 2026-12-06).
-- Nei CHECK un risultato NULL vale come superato: le condizioni sono scritte in modo da non
-- dare mai NULL (IS NOT DISTINCT FROM, CASE), altrimenti un valore mancante passerebbe.
-- Gestiti dal backend, non dal database:
--   - sottoclasse ammessa per classe e livello, limiti della maestria;
--   - maestria ⊆ competenze (una FK composta romperebbe la sostituzione delle due collezioni
--     nello stesso flush, perché Hibernate non garantisce l'ordine tra le due tabelle);
--   - discendenza draconica obbligatoria per DRAGONBORN (i personaggi esistenti non ce l'hanno);
--   - versatile_die solo con la proprietà VERSATILE (è in un'altra tabella).

-- ---------------------------------------------------------------------------
-- Personaggi: nuovi campi della scheda e stato di combattimento
-- ---------------------------------------------------------------------------
ALTER TABLE characters
    ADD COLUMN subrace              varchar(20),
    ADD COLUMN draconic_ancestry    varchar(10),
    ADD COLUMN custom_subclass_name varchar(50),
    ADD COLUMN armor_worn           varchar(10) NOT NULL DEFAULT 'NONE',
    ADD COLUMN shield_equipped      boolean     NOT NULL DEFAULT false,
    ADD COLUMN hit_dice_spent       integer     NOT NULL DEFAULT 0,
    ADD COLUMN exhaustion           integer     NOT NULL DEFAULT 0,
    ADD COLUMN death_save_successes integer     NOT NULL DEFAULT 0,
    ADD COLUMN death_save_failures  integer     NOT NULL DEFAULT 0,
    ADD COLUMN dead                 boolean     NOT NULL DEFAULT false;

-- La sottoclasse di testo libero diventa CUSTOM con lo stesso testo come nome; un testo vuoto
-- o di soli spazi equivale a nessuna sottoclasse.
UPDATE characters SET subclass = NULL WHERE btrim(subclass) = '';
UPDATE characters SET custom_subclass_name = subclass, subclass = 'CUSTOM' WHERE subclass IS NOT NULL;
ALTER TABLE characters ALTER COLUMN subclass TYPE varchar(20);

-- Ogni razza con sottorazze ne ha una sola nell'SRD: si imposta in automatico.
UPDATE characters SET subrace = CASE race
    WHEN 'DWARF'    THEN 'HILL_DWARF'
    WHEN 'ELF'      THEN 'HIGH_ELF'
    WHEN 'HALFLING' THEN 'LIGHTFOOT_HALFLING'
    WHEN 'GNOME'    THEN 'ROCK_GNOME'
END;

ALTER TABLE characters
    -- Il CASE dà la sottorazza attesa, NULL per le razze che non ne hanno.
    ADD CONSTRAINT ck_characters_subrace CHECK (subrace IS NOT DISTINCT FROM CASE race
        WHEN 'DWARF'    THEN 'HILL_DWARF'
        WHEN 'ELF'      THEN 'HIGH_ELF'
        WHEN 'HALFLING' THEN 'LIGHTFOOT_HALFLING'
        WHEN 'GNOME'    THEN 'ROCK_GNOME'
    END),
    ADD CONSTRAINT ck_characters_draconic_ancestry CHECK (
        draconic_ancestry IS NULL OR (race = 'DRAGONBORN' AND draconic_ancestry IN (
            'BLACK', 'BLUE', 'BRASS', 'BRONZE', 'COPPER', 'GOLD', 'GREEN', 'RED', 'SILVER', 'WHITE'))),
    ADD CONSTRAINT ck_characters_subclass CHECK (subclass IN (
        'BERSERKER', 'LORE', 'LIFE', 'LAND', 'CHAMPION', 'OPEN_HAND', 'DEVOTION', 'HUNTER',
        'THIEF', 'DRACONIC', 'FIEND', 'EVOCATION', 'CUSTOM')),
    ADD CONSTRAINT ck_characters_custom_subclass_name CHECK (
        (subclass IS NOT DISTINCT FROM 'CUSTOM') = (custom_subclass_name IS NOT NULL) AND
        (custom_subclass_name IS NULL OR char_length(custom_subclass_name) BETWEEN 1 AND 50)),
    ADD CONSTRAINT ck_characters_armor_worn CHECK (armor_worn IN ('NONE', 'LIGHT', 'MEDIUM', 'HEAVY')),
    ADD CONSTRAINT ck_characters_hit_dice_spent CHECK (hit_dice_spent BETWEEN 0 AND level),
    ADD CONSTRAINT ck_characters_exhaustion CHECK (exhaustion BETWEEN 0 AND 6),
    ADD CONSTRAINT ck_characters_death_saves CHECK (
        death_save_successes BETWEEN 0 AND 3 AND death_save_failures BETWEEN 0 AND 3);

-- ---------------------------------------------------------------------------
-- Maestria e condizioni (tabelle figlie: la PK composta impedisce i duplicati)
-- ---------------------------------------------------------------------------
CREATE TABLE character_skill_expertise (
    character_id uuid        NOT NULL,
    skill        varchar(20) NOT NULL,

    CONSTRAINT pk_character_skill_expertise PRIMARY KEY (character_id, skill),
    CONSTRAINT fk_character_skill_expertise_character
        FOREIGN KEY (character_id) REFERENCES characters (id) ON DELETE CASCADE,
    CONSTRAINT ck_character_skill_expertise_skill CHECK (skill IN (
        'ACROBATICS', 'ANIMAL_HANDLING', 'ARCANA', 'ATHLETICS', 'DECEPTION', 'HISTORY',
        'INSIGHT', 'INTIMIDATION', 'INVESTIGATION', 'MEDICINE', 'NATURE', 'PERCEPTION',
        'PERFORMANCE', 'PERSUASION', 'RELIGION', 'SLEIGHT_OF_HAND', 'STEALTH', 'SURVIVAL'))
);

CREATE TABLE character_conditions (
    character_id uuid        NOT NULL,
    condition    varchar(20) NOT NULL,

    CONSTRAINT pk_character_conditions PRIMARY KEY (character_id, condition),
    CONSTRAINT fk_character_conditions_character
        FOREIGN KEY (character_id) REFERENCES characters (id) ON DELETE CASCADE,
    CONSTRAINT ck_character_conditions_condition CHECK (condition IN (
        'BLINDED', 'CHARMED', 'DEAFENED', 'FRIGHTENED', 'GRAPPLED', 'INCAPACITATED', 'INVISIBLE',
        'PARALYZED', 'PETRIFIED', 'POISONED', 'PRONE', 'RESTRAINED', 'STUNNED', 'UNCONSCIOUS'))
);

-- ---------------------------------------------------------------------------
-- Attacchi
-- ---------------------------------------------------------------------------
-- position conserva l'ordine di invio. Niente UNIQUE (character_id, position): Hibernate esegue
-- gli INSERT prima dei DELETE, quindi sostituire la lista violerebbe il vincolo.
CREATE TABLE attacks (
    id                 uuid         NOT NULL DEFAULT gen_random_uuid(),
    character_id       uuid         NOT NULL,
    position           integer      NOT NULL,
    name               varchar(50)  NOT NULL,
    kind               varchar(10)  NOT NULL,
    ability            varchar(3)   NOT NULL,
    proficient         boolean      NOT NULL,
    damage_dice_count  integer      NOT NULL,
    damage_die         varchar(3)   NOT NULL,
    versatile_die      varchar(3),
    damage_type        varchar(20)  NOT NULL,
    magic_bonus        integer      NOT NULL DEFAULT 0,
    normal_range       integer,
    long_range         integer,
    srd_weapon         varchar(100),
    notes              varchar(500),

    CONSTRAINT pk_attacks PRIMARY KEY (id),
    CONSTRAINT fk_attacks_character FOREIGN KEY (character_id) REFERENCES characters (id) ON DELETE CASCADE,
    CONSTRAINT ck_attacks_position CHECK (position >= 0),
    CONSTRAINT ck_attacks_name_length CHECK (char_length(name) BETWEEN 1 AND 50),
    CONSTRAINT ck_attacks_kind CHECK (kind IN ('MELEE', 'RANGED')),
    CONSTRAINT ck_attacks_ability CHECK (ability IN ('STR', 'DEX', 'CON', 'INT', 'WIS', 'CHA')),
    CONSTRAINT ck_attacks_damage_dice_count CHECK (damage_dice_count BETWEEN 1 AND 20),
    CONSTRAINT ck_attacks_dice CHECK (
        damage_die IN ('D4', 'D6', 'D8', 'D10', 'D12') AND
        (versatile_die IS NULL OR versatile_die IN ('D4', 'D6', 'D8', 'D10', 'D12'))),
    CONSTRAINT ck_attacks_damage_type CHECK (damage_type IN (
        'ACID', 'BLUDGEONING', 'COLD', 'FIRE', 'FORCE', 'LIGHTNING', 'NECROTIC',
        'PIERCING', 'POISON', 'PSYCHIC', 'RADIANT', 'SLASHING', 'THUNDER')),
    CONSTRAINT ck_attacks_magic_bonus CHECK (magic_bonus BETWEEN 0 AND 3),
    CONSTRAINT ck_attacks_ranges CHECK (
        (normal_range IS NULL OR normal_range BETWEEN 1 AND 1000) AND
        (long_range IS NULL OR (normal_range IS NOT NULL AND long_range BETWEEN normal_range AND 1000)))
);

CREATE INDEX ix_attacks_character_id ON attacks (character_id);

CREATE TABLE attack_properties (
    attack_id uuid        NOT NULL,
    property  varchar(20) NOT NULL,

    CONSTRAINT pk_attack_properties PRIMARY KEY (attack_id, property),
    CONSTRAINT fk_attack_properties_attack FOREIGN KEY (attack_id) REFERENCES attacks (id) ON DELETE CASCADE,
    CONSTRAINT ck_attack_properties_property CHECK (property IN (
        'AMMUNITION', 'FINESSE', 'HEAVY', 'LIGHT', 'LOADING', 'REACH', 'SPECIAL',
        'THROWN', 'TWO_HANDED', 'VERSATILE'))
);

-- ---------------------------------------------------------------------------
-- Privilegi personalizzati
-- ---------------------------------------------------------------------------
CREATE TABLE custom_features (
    id           uuid          NOT NULL DEFAULT gen_random_uuid(),
    character_id uuid          NOT NULL,
    position     integer       NOT NULL,
    name         varchar(50)   NOT NULL,
    source       varchar(50),
    min_level    integer       NOT NULL DEFAULT 1,
    action_cost  varchar(15)   NOT NULL,
    max_uses     integer,
    recharge     varchar(15),
    uses_spent   integer       NOT NULL DEFAULT 0,
    description  varchar(2000),

    CONSTRAINT pk_custom_features PRIMARY KEY (id),
    CONSTRAINT fk_custom_features_character
        FOREIGN KEY (character_id) REFERENCES characters (id) ON DELETE CASCADE,
    CONSTRAINT ck_custom_features_position CHECK (position >= 0),
    CONSTRAINT ck_custom_features_name_length CHECK (char_length(name) BETWEEN 1 AND 50),
    CONSTRAINT ck_custom_features_min_level CHECK (min_level BETWEEN 1 AND 20),
    CONSTRAINT ck_custom_features_action_cost CHECK (action_cost IN (
        'ACTION', 'BONUS_ACTION', 'REACTION', 'FREE', 'PASSIVE')),
    -- recharge solo insieme a max_uses; senza limite di usi non si spende nulla.
    CONSTRAINT ck_custom_features_uses CHECK (CASE
        WHEN max_uses IS NULL THEN recharge IS NULL AND uses_spent = 0
        ELSE max_uses BETWEEN 1 AND 99 AND recharge IS NOT NULL
            AND recharge IN ('SHORT_REST', 'LONG_REST', 'NONE') AND uses_spent BETWEEN 0 AND max_uses
    END)
);

CREATE INDEX ix_custom_features_character_id ON custom_features (character_id);
