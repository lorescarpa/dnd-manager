-- Stato dei privilegi automatizzati (docs/domain.md, "Privilegi automatizzati"): usi spesi delle
-- risorse ed effetti attivi. Chi ha quali risorse, con quale massimo, lo calcola il backend da
-- classe, livello, razza e scelte: qui c'è solo lo stato che cambia con le azioni e i riposi.
-- Le chiavi sono testo nel formato di CatalogKey (api.yaml), non enum: alcune dipendono dalle
-- scelte del personaggio (es. una supplica, il tipo di Resilienza immonda).

-- Usi spesi; nessuna riga = 0 usi spesi (i riposi cancellano le righe invece di scrivere zeri).
CREATE TABLE character_resource_uses (
    character_id uuid        NOT NULL,
    resource_key varchar(50) NOT NULL,
    used         integer     NOT NULL,

    CONSTRAINT pk_character_resource_uses PRIMARY KEY (character_id, resource_key),
    CONSTRAINT fk_character_resource_uses_character
        FOREIGN KEY (character_id) REFERENCES characters (id) ON DELETE CASCADE,
    CONSTRAINT ck_character_resource_uses_key CHECK (resource_key ~ '^[A-Z0-9]+(_[A-Z0-9]+)*$'),
    CONSTRAINT ck_character_resource_uses_used CHECK (used >= 1)
);

CREATE TABLE character_active_effects (
    character_id uuid        NOT NULL,
    effect_key   varchar(50) NOT NULL,

    CONSTRAINT pk_character_active_effects PRIMARY KEY (character_id, effect_key),
    CONSTRAINT fk_character_active_effects_character
        FOREIGN KEY (character_id) REFERENCES characters (id) ON DELETE CASCADE,
    CONSTRAINT ck_character_active_effects_key CHECK (effect_key ~ '^[A-Z0-9]+(_[A-Z0-9]+)*$')
);
