-- La scheda del personaggio usa il catalogo SRD: scelte dei privilegi, incantesimi e arma SRD degli
-- attacchi. Il backend valida le chiavi prima di salvare (errore 400); le FK sono una seconda
-- protezione. Il catalogo non si cancella: un aggiornamento dei dati è una nuova migrazione.

-- ---------------------------------------------------------------------------
-- Scelte dei privilegi (es. stile di combattimento, suppliche)
-- ---------------------------------------------------------------------------
CREATE TABLE character_feature_choices (
    character_id uuid         NOT NULL,
    feature_key  varchar(100) NOT NULL,
    option_key   varchar(100) NOT NULL,

    CONSTRAINT pk_character_feature_choices PRIMARY KEY (character_id, feature_key, option_key),
    CONSTRAINT fk_character_feature_choices_character
        FOREIGN KEY (character_id) REFERENCES characters (id) ON DELETE CASCADE,
    -- L'opzione deve appartenere al privilegio.
    CONSTRAINT fk_character_feature_choices_option
        FOREIGN KEY (feature_key, option_key) REFERENCES srd_feature_options (feature_key, option_key)
);

-- ---------------------------------------------------------------------------
-- Arma SRD da cui è stato precompilato un attacco (solo provenienza)
-- ---------------------------------------------------------------------------
ALTER TABLE attacks
    ADD CONSTRAINT fk_attacks_srd_weapon FOREIGN KEY (srd_weapon) REFERENCES srd_weapons (key);

-- ---------------------------------------------------------------------------
-- Incantesimi del personaggio (quelli sempre preparati della sottoclasse non si salvano)
-- ---------------------------------------------------------------------------
CREATE TABLE character_spells (
    character_id uuid         NOT NULL,
    spell_key    varchar(100) NOT NULL,
    prepared     boolean      NOT NULL DEFAULT false,

    CONSTRAINT pk_character_spells PRIMARY KEY (character_id, spell_key),
    CONSTRAINT fk_character_spells_character
        FOREIGN KEY (character_id) REFERENCES characters (id) ON DELETE CASCADE,
    CONSTRAINT fk_character_spells_spell FOREIGN KEY (spell_key) REFERENCES srd_spells (key)
);
