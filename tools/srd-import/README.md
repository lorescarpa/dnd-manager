# Importazione dei dati SRD

Lo script `generate_srd_migration.py` genera `backend/src/main/resources/db/migration/V4__srd_data.sql`
con il catalogo SRD 5.1 (incantesimi, privilegi, tabelle da incantatore, armi) a partire dal dataset
`5e-database` a un commit fissato (vedi `docs/decisions.md`, "Dati SRD").

```sh
python tools/srd-import/generate_srd_migration.py                # scarica i file dal commit fissato
python tools/srd-import/generate_srd_migration.py --source DIR   # legge i file da una cartella locale
```

- Richiede Python 3 con la sola libreria standard.
- L'output è ordinato: con lo stesso commit si ottiene sempre lo stesso file.
- Ogni valore viene convertito negli enum di `docs/api.yaml`; un dato inatteso ferma lo script con
  un messaggio, invece di essere scartato in silenzio.
- La migrazione generata non si modifica a mano. Una volta applicata non si rigenera: un
  aggiornamento del dataset diventa una nuova migrazione.
- Lo schema delle tabelle è in `V3__srd_schema.sql`, scritto a mano.
- Correzioni ai dati, documentate nello script: armi senza dadi escluse, proprietà `monk` ignorata,
  i 5d8 di Sleep non sono danni, il dado extra di Flame Strike va alla prima voce di danno,
  Guardian of Faith aggiunto agli incantesimi del dominio della Vita (mancante nel dataset).
