-- Stato degli incantesimi del personaggio (docs/domain.md, "Stato di combattimento"): slot spesi,
-- slot extra di Magia flessibile, slot del patto spesi e concentrazione.
--
-- Gli slot sono array di 9 interi, uno per livello (indice 1 = 1° livello). Il limite
-- "usati ≤ massimo" lo controlla il backend, perché il massimo viene dalla tabella di classe.
-- Nei CHECK un NULL passerebbe: array_position(…, NULL) IS NULL esclude gli elementi NULL e
-- array_ndims dà NULL solo per l'array vuoto, che cardinality = 9 rifiuta comunque.

ALTER TABLE characters
    ADD COLUMN concentration_spell varchar(100),
    ADD COLUMN spell_slots_used    integer[] NOT NULL DEFAULT '{0,0,0,0,0,0,0,0,0}',
    ADD COLUMN extra_spell_slots   integer[] NOT NULL DEFAULT '{0,0,0,0,0,0,0,0,0}',
    ADD COLUMN pact_slots_used     integer   NOT NULL DEFAULT 0,

    ADD CONSTRAINT fk_characters_concentration_spell
        FOREIGN KEY (concentration_spell) REFERENCES srd_spells (key),
    ADD CONSTRAINT ck_characters_spell_slots_used CHECK (
        array_ndims(spell_slots_used) = 1 AND cardinality(spell_slots_used) = 9 AND
        array_position(spell_slots_used, NULL) IS NULL AND 0 <= ALL (spell_slots_used)),
    ADD CONSTRAINT ck_characters_extra_spell_slots CHECK (
        array_ndims(extra_spell_slots) = 1 AND cardinality(extra_spell_slots) = 9 AND
        array_position(extra_spell_slots, NULL) IS NULL AND 0 <= ALL (extra_spell_slots)),
    ADD CONSTRAINT ck_characters_pact_slots_used CHECK (pact_slots_used >= 0);
