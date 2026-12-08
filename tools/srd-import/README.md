# Importazione dei dati SRD

Lo script `generate_srd_migration.py` genera, in `backend/src/main/resources/db/migration`, a partire
dal dataset `5e-database` a un commit fissato (vedi `docs/decisions.md`, "Dati SRD"):

- `V4__srd_data.sql`: il catalogo SRD 5.1 (incantesimi, privilegi, tabelle da incantatore, armi);
- `V8__srd_feature_data.sql`: i dati dei privilegi automatizzati (valori per livello delle classi,
  tratti di razza, discendenze draconiche, armi da monaco).

```sh
python tools/srd-import/generate_srd_migration.py                # scarica i file dal commit fissato
python tools/srd-import/generate_srd_migration.py --source DIR   # legge i file da una cartella locale
```

- Richiede Python 3 con la sola libreria standard.
- L'output è ordinato: con lo stesso commit si ottiene sempre lo stesso file.
- Ogni valore viene convertito negli enum di `docs/api.yaml`; un dato inatteso ferma lo script con
  un messaggio, invece di essere scartato in silenzio.
- Le migrazioni generate non si modificano a mano. Una volta applicate il loro contenuto non cambia:
  rilanciare lo script deve produrre gli stessi file (su Windows può cambiare solo il fine riga), e
  un aggiornamento del dataset diventa una nuova migrazione.
- Lo schema delle tabelle è scritto a mano: `V3__srd_schema.sql` e `V7__srd_feature_data_schema.sql`.
- Correzioni ai dati, documentate nello script: armi senza dadi escluse, proprietà `monk` fuori
  dalle proprietà delle armi (in V8 è la colonna `monk`), i 5d8 di Sleep non sono danni, il dado
  extra di Flame Strike va alla prima voce di danno, Guardian of Faith aggiunto agli incantesimi del
  dominio della Vita (mancante nel dataset).
- Valori per livello non importati perché descrittivi: gradi di sfida di Distruggere non morti e
  Forma selvatica, movimenti della Forma selvatica. Il 9999 del dataset ("senza limite") diventa NULL.
