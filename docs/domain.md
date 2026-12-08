# Modello di dominio – D&D Manager

## Obiettivo

Applicazione web per creare e gestire schede personaggio di D&D 5e (SRD 5.1)
e condividerle all'interno di campagne gestite da un Master. Include un assistente al turno di
combattimento che mostra le opzioni del personaggio e aggiorna punti ferita e risorse.

## Glossario

- **Master (DM)**: utente che crea e gestisce una campagna.
- **Giocatore**: utente che partecipa a una campagna con un proprio personaggio.
- **Campagna**: sessione di gioco in cui un gruppo di giocatori (il party) interpreta gli stessi personaggi attraverso un arco narrativo che si sviluppa nel tempo
- **Privilegio**: capacità concessa da classe, sottoclasse o razza (es. Ira, Attacco furtivo, Soffio).
- **Risorsa**: uso limitato di un privilegio o di un incantesimo (usi di Ira, slot incantesimo,
  dadi vita) che si consuma e si recupera con i riposi.
- **Dati di riferimento SRD**: catalogo in sola lettura di incantesimi, privilegi, tabelle per
  livello e armi, importato dall'SRD 5.1 (vedi [Dati di riferimento SRD](#dati-di-riferimento-srd)).

## Entità

### Utente

| Campo        | Tipo      | Vincoli               | Note                         |
| ------------ | --------- | --------------------- | ---------------------------- |
| id           | UUID      | PK                    |                              |
| email        | string    | unica, obbligatoria   | usata per il login           |
| passwordHash | string    | obbligatoria          | mai esposta nelle API        |
| displayName  | string    | 3–30 caratteri        | nome mostrato nelle campagne |
| createdAt    | timestamp | impostato dal sistema |                              |

Regole:

- Un utente può possedere più personaggi.
- Un utente può essere Master di una campagna e Giocatore in un'altra.

### Personaggio

#### Campi salvati

| Campo                    | Tipo                     | Vincoli                                          | Persistenza / note                                                              |
| ------------------------ | ------------------------ | ------------------------------------------------ | ------------------------------------------------------------------------------- |
| id                       | UUID                     | PK, generato dal sistema                         |                                                                                 |
| ownerId                  | UUID                     | FK → Utente, obbligatorio                        | impostato dal backend dall'utente autenticato, mai dal client                   |
| campaignId               | UUID                     | FK → Campagna, nullable                          | impostato solo tramite join/rimozione dalla campagna                            |
| name                     | string                   | 1–50 caratteri, obbligatorio                     |                                                                                 |
| race                     | enum Race                | obbligatorio, valori SRD 5.1                     | razze base                                                                      |
| subrace                  | enum Subrace             | vedi regole                                      | sottorazze SRD: HILL_DWARF, HIGH_ELF, LIGHTFOOT_HALFLING, ROCK_GNOME             |
| draconicAncestry         | enum DraconicAncestry    | obbligatoria per DRAGONBORN, assente per le altre | 10 valori SRD; decide tipo di danno del Soffio e resistenza                     |
| characterClass           | enum CharacterClass      | obbligatorio, valori SRD 5.1                     |                                                                                 |
| subclass                 | enum Subclass            | opzionale, vedi regole                           | le 12 sottoclassi SRD più CUSTOM                                                |
| customSubclassName       | string                   | 1–50 caratteri; obbligatorio solo se CUSTOM      | sottoclasse non SRD: solo il nome, nessun effetto automatico                    |
| level                    | int                      | 1–20, default 1                                  |                                                                                 |
| alignment                | enum Alignment           | obbligatorio (9 valori)                          |                                                                                 |
| abilityScores            | 6 × int                  | ciascuno 1–20                                    | 6 colonne (str_score … cha_score), oggetto incorporato                          |
| savingThrowProficiencies | set AbilityKey           | 0–6 valori, nessun duplicato                     | tabella figlia                                                                  |
| skillProficiencies       | set SkillKey             | valori tra le 18 abilità, nessun duplicato       | tabella figlia                                                                  |
| skillExpertise           | set SkillKey             | sottoinsieme di skillProficiencies, vedi regole  | maestria: raddoppia il bonus di competenza                                      |
| featureChoices           | set (privilegio, opzione) | opzioni ammesse dal catalogo, vedi regole       | scelte fatte salendo di livello (stile di combattimento, suppliche, metamagia…) |
| armorClass               | int                      | 1–30                                             | inserita dall'utente (niente calcolo dall'armatura)                             |
| armorWorn                | enum ArmorCategory       | NONE, LIGHT, MEDIUM, HEAVY; default NONE         | serve solo alle condizioni dei privilegi (es. Difesa senza armatura)            |
| shieldEquipped           | boolean                  | default false                                    | come armorWorn                                                                  |
| speed                    | int                      | 0–120                                            | in ft, velocità base; default dalla razza in creazione (SRD: 25 nano/gnomo/halfling, 30 altre) |
| maxHp                    | int                      | ≥ 1                                              | [D] salvato, non calcolato (i giocatori tirano i dadi)                          |
| currentHp                | int                      | 0 ≤ currentHp ≤ maxHpEffettivo                   |                                                                                 |
| temporaryHp              | int                      | ≥ 0                                              |                                                                                 |
| version                  | int                      | gestito dal sistema                              | blocco ottimistico: aggiornamento rifiutato se la versione non corrisponde      |
| createdAt / updatedAt    | timestamp                | gestiti dal sistema                              |                                                                                 |

#### Stato di combattimento e risorse (campi salvati)

Si salva tutto ciò che dura oltre il turno o che si ripristina con un riposo. Questi campi non si
modificano con la PUT della scheda ma con le azioni di combattimento e di riposo (vedi
[Combattimento](#combattimento)).

| Campo               | Tipo                         | Vincoli                                    | Note                                                                     |
| ------------------- | ---------------------------- | ------------------------------------------ | ------------------------------------------------------------------------ |
| hitDiceSpent        | int                          | 0 ≤ hitDiceSpent ≤ level                   | dadi vita spesi; il tipo di dado dipende dalla classe                    |
| exhaustion          | int                          | 0–6                                        | livello di indebolimento; 6 = morto                                      |
| deathSaveSuccesses  | int                          | 0–3                                        | significativo solo a 0 PF                                                |
| deathSaveFailures   | int                          | 0–3                                        | 3 = morto                                                                |
| dead                | boolean                      | default false                              |                                                                          |
| conditions          | set Condition                | le 14 condizioni SRD (indebolimento a parte) | tabella figlia                                                         |
| concentrationSpell  | chiave incantesimo           | nullable, FK → catalogo incantesimi        | incantesimo su cui il personaggio mantiene la concentrazione             |
| spellSlotsUsed      | 9 × int                      | 0 ≤ usati ≤ slot disponibili del livello   | slot incantesimo spesi, per livello 1–9                                  |
| extraSpellSlots     | 9 × int                      | ≥ 0                                        | slot creati con Magia flessibile (stregone); spariscono al riposo lungo  |
| pactSlotsUsed       | int                          | 0 ≤ usati ≤ slot del patto                 | solo warlock (Magia del patto)                                           |
| resourcesUsed       | mappa risorsa → int          | 0 ≤ usati ≤ massimo calcolato              | tabella figlia; es. RAGE, KI, LAY_ON_HANDS (in PF), SECOND_WIND          |
| activeEffects       | set ActiveEffect             | solo effetti del catalogo                  | effetti che durano più turni e cambiano i calcoli (es. Ira attiva)       |

#### Attacchi (entità figlia, 1 personaggio → N attacchi)

Gli attacchi con armi li definisce l'utente. Il colpo senz'armi non si salva: è sempre disponibile
e calcolato dal backend.

| Campo           | Tipo                 | Vincoli                                | Note                                                          |
| --------------- | -------------------- | -------------------------------------- | ------------------------------------------------------------- |
| id              | UUID                 | PK                                     |                                                               |
| characterId     | UUID                 | FK → Personaggio                       | cancellato insieme al personaggio                             |
| name            | string               | 1–50 caratteri                         |                                                               |
| kind            | enum                 | MELEE, RANGED                          |                                                               |
| ability         | enum AbilityKey      | obbligatoria                           | caratteristica per colpire e danni (di solito FOR o DES)      |
| proficient      | boolean              |                                        | competenza nell'arma                                          |
| damageDice      | int + enum Die       | 1–20 dadi; d4, d6, d8, d10, d12        | es. 1d8                                                       |
| versatileDie    | enum Die             | opzionale; solo con proprietà VERSATILE | dado a due mani                                              |
| damageType      | enum DamageType      | 13 tipi SRD                            |                                                               |
| magicBonus      | int                  | 0–3                                    | si somma a colpire e ai danni                                 |
| properties      | set WeaponProperty   | proprietà SRD                          | es. FINESSE, LIGHT, HEAVY, TWO_HANDED, THROWN, REACH          |
| normalRange / longRange | int          | opzionali, in ft                       |                                                               |
| srdWeapon       | chiave arma          | opzionale, FK → catalogo armi          | solo provenienza: l'utente può precompilare da un'arma SRD    |
| notes           | string               | opzionale, max 500 caratteri           |                                                               |

Un personaggio ha al massimo 20 attacchi.

#### Incantesimi del personaggio (entità figlia)

| Campo       | Tipo               | Vincoli                                   | Note                                                            |
| ----------- | ------------------ | ----------------------------------------- | --------------------------------------------------------------- |
| characterId | UUID               | FK → Personaggio, PK con spell            |                                                                 |
| spell       | chiave incantesimo | FK → catalogo incantesimi                 |                                                                 |
| prepared    | boolean            |                                           | significativo solo per le classi che preparano gli incantesimi  |

Gli incantesimi sempre preparati della sottoclasse (es. incantesimi di dominio) non si salvano: li
calcola il backend.

#### Privilegi personalizzati (entità figlia)

Servono per tutto ciò che non è nell'SRD (sottoclassi CUSTOM, talenti, regole della casa). Vengono
mostrati nella schermata di combattimento e i loro usi si recuperano con i riposi, ma il backend non
ne calcola gli effetti.

| Campo       | Tipo            | Vincoli                                               | Note                                     |
| ----------- | --------------- | ----------------------------------------------------- | ---------------------------------------- |
| id          | UUID            | PK                                                    |                                          |
| characterId | UUID            | FK → Personaggio                                      | cancellato insieme al personaggio        |
| name        | string          | 1–50 caratteri                                        |                                          |
| source      | string          | opzionale, max 50 caratteri                           | es. nome della sottoclasse o del talento |
| minLevel    | int             | 1–20, default 1                                       | livello da cui è disponibile             |
| actionCost  | enum ActionCost | ACTION, BONUS_ACTION, REACTION, FREE, PASSIVE         |                                          |
| maxUses     | int             | opzionale, ≥ 1; assente = senza limite                |                                          |
| recharge    | enum Recharge   | SHORT_REST, LONG_REST, NONE; obbligatorio con maxUses |                                          |
| usesSpent   | int             | 0 ≤ usesSpent ≤ maxUses                               | salvato come le altre risorse            |
| description | string          | opzionale, max 2000 caratteri                         | testo scritto dall'utente                |

Un personaggio ha al massimo 50 privilegi personalizzati.

#### Inventario (entità figlia, 1 personaggio → N oggetti)

| Campo       | Tipo   | Vincoli                      | Note                              |
| ----------- | ------ | ---------------------------- | --------------------------------- |
| id          | UUID   | PK                           |                                   |
| characterId | UUID   | FK → Personaggio             | cancellato insieme al personaggio |
| name        | string | 1–100 caratteri              | testo libero                      |
| quantity    | int    | ≥ 1                          |                                   |
| notes       | string | opzionale, max 500 caratteri | danni, effetti, descrizione       |

#### Campi calcolati (non salvati, calcolati dal backend in lettura)

| Campo                | Formula                                                                                       |
| -------------------- | --------------------------------------------------------------------------------------------- |
| abilityModifier(X)   | ⌊(punteggio X − 10) / 2⌋                                                                      |
| proficiencyBonus     | 2 + ⌊(level − 1) / 4⌋                                                                         |
| initiative           | abilityModifier(DEX) + bonus ai check non competenti (vedi skill)                             |
| savingThrow(X)       | abilityModifier(X) + (X ∈ savingThrowProficiencies ? proficiencyBonus : 0)                    |
| skill(S)             | abilityModifier(caratteristica di S) + bonus di competenza di S (vedi sotto)                  |
| passivePerception    | 10 + skill(Percezione)                                                                        |
| maxHpEffettivo       | maxHp, dimezzato per difetto con indebolimento ≥ 4                                            |
| hitDie / hitDiceMax  | dado vita della classe / level                                                                |
| spellcastingAbility  | dalla classe (bardo, paladino, stregone, warlock: CAR; chierico, druido, ranger: SAG; mago: INT) |
| spellSaveDc          | 8 + proficiencyBonus + abilityModifier(spellcastingAbility)                                   |
| spellAttackBonus     | proficiencyBonus + abilityModifier(spellcastingAbility)                                       |
| spellSlotsMax(L)     | dalla tabella della classe per livello (dati SRD), più extraSpellSlots                        |
| pactSlots            | numero e livello degli slot del patto per livello da warlock (dati SRD)                       |
| resourcesMax         | massimo di ogni risorsa da classe, sottoclasse, livello e caratteristiche                     |
| attacchi             | per ogni attacco e per il colpo senz'armi: bonus per colpire, dadi e bonus ai danni, intervallo di critico |
| difese               | resistenze, immunità e vulnerabilità da razza, sottorazza, discendenza, privilegi ed effetti attivi |
| velocità effettiva   | speed più i bonus dei privilegi, con i limiti di indebolimento e condizioni                   |
| stato vitale         | CONSCIOUS, UNCONSCIOUS (0 PF, tiri contro la morte in corso), STABLE, DEAD                     |
| opzioni disponibili  | azioni, azioni bonus, reazioni e incantesimi che il personaggio può usare ora, con il costo   |

Bonus di competenza di un'abilità S:

- con maestria (S ∈ skillExpertise): 2 × proficiencyBonus;
- con competenza: proficiencyBonus;
- senza competenza: ⌊proficiencyBonus / 2⌋ con Factotum (bardo dal 2° livello), ⌈proficiencyBonus / 2⌉
  per FOR, DES e COS con Atleta straordinario (Campione dal 7° livello), altrimenti 0.

Lo stesso bonus per i check non competenti vale per l'iniziativa, che è un check di Destrezza.

#### Regole

- Un personaggio ha un solo proprietario; la proprietà non è trasferibile.
- Un personaggio partecipa al massimo a una campagna.
- Cambiare il livello non modifica maxHp: l'utente lo aggiorna a mano.
- La caratteristica associata a ogni abilità è fissa (dati di riferimento, non modificabili).
- **Sottorazza**: obbligatoria per DWARF (HILL_DWARF), ELF (HIGH_ELF), HALFLING (LIGHTFOOT_HALFLING) e
  GNOME (ROCK_GNOME), assente per le altre razze.
- **Discendenza draconica**: obbligatoria per DRAGONBORN, assente per le altre razze.
- **Sottoclasse**: deve appartenere alla classe del personaggio (CUSTOM vale per tutte) e si può
  indicare solo dal livello in cui la classe la ottiene (1: chierico, stregone, warlock; 2: druido,
  mago; 3: le altre).
- **Maestria**: solo ladro (2 abilità dal 1° livello, 4 dal 6°) e bardo (2 dal 3°, 4 dal 10°).
- **Scelte dei privilegi**: ogni opzione deve appartenere al privilegio, il privilegio deve essere
  disponibile a quel livello e il numero di scelte non può superare quello ammesso (es. suppliche del
  warlock per livello). I prerequisiti dell'opzione (livello, altra scelta, incantesimo conosciuto)
  devono essere soddisfatti.
- **Incantesimi del personaggio**: ogni incantesimo deve appartenere alla lista della classe o
  all'elenco ampliato della sottoclasse, e il suo livello non può superare quello degli slot che il
  personaggio può avere. I limiti di trucchetti, incantesimi conosciuti e incantesimi preparati
  dipendono da classe, livello e caratteristica da incantatore (dati SRD). Il bardo può scegliere
  incantesimi di qualsiasi lista con Segreti magici.
- Se un cambio della scheda (livello, classe, caratteristiche) rende non validi dati salvati
  (sottoclasse, maestria, scelte, incantesimi), la PUT viene rifiutata finché l'utente
  non li corregge. Gli slot e le risorse usati oltre il nuovo massimo vengono riportati al massimo.

### Campagna

#### Campi salvati

| Campo                 | Tipo      | Vincoli                                 | Note                                                          |
| --------------------- | --------- | --------------------------------------- | ------------------------------------------------------------- |
| id                    | UUID      | PK, generato dal sistema                |                                                               |
| title                 | string    | 1–100 caratteri, obbligatorio           |                                                               |
| description           | string    | opzionale, max 2000 caratteri           |                                                               |
| dmId                  | UUID      | FK → Utente, obbligatorio               | impostato dal backend dall'utente autenticato, mai dal client |
| inviteCode            | string    | unico, 8 caratteri alfanumerici casuali | generato alla creazione, rigenerabile dal DM                  |
| createdAt / updatedAt | timestamp | gestiti dal sistema                     |                                                               |

#### Legame con i personaggi

- Personaggio.campaignId: UUID nullable, FK → Campagna.
- I partecipanti della campagna sono i proprietari dei personaggi collegati (dato derivato, non salvato).

#### Regole

- Un personaggio appartiene al massimo a una campagna.
- Un utente può avere al massimo un personaggio per campagna.
- Il DM non può collegare propri personaggi alla campagna che gestisce. [D]
- Un giocatore entra inserendo l'inviteCode e scegliendo uno dei propri personaggi non ancora assegnati.
- Rigenerare l'inviteCode invalida quello precedente; i partecipanti già presenti restano.
- Un giocatore può ritirare il proprio personaggio; il DM può rimuovere qualsiasi personaggio.
- Eliminare una campagna scollega i personaggi (campaignId = null), non li cancella.
- Eliminare un personaggio lo rimuove dalla campagna.

#### Fuori scope (v1)

- Stato della campagna (attiva/archiviata), numero massimo di giocatori, passaggio del ruolo di DM,
  inviti diretti via email, sessioni e note di gioco, PNG gestiti dal DM.

## Combattimento

La schermata di combattimento assiste il giocatore durante il proprio turno. Il backend calcola i
valori e applica le regole che cambiano lo stato salvato; il frontend tira i dadi, gestisce lo stato
del turno e propone le opzioni.

### Stato del turno (solo frontend, non salvato)

Si perde ricaricando la pagina: round corrente, azione, azione bonus, reazione e interazione con un
oggetto già usate, movimento speso, bonus temporaneo alla CA (es. copertura), vantaggio o svantaggio
scelti, Attacco furtivo già usato nel turno, risultati dei tiri, registro del combattimento.

### Tiri di dado

- Ogni tiro può essere fatto dall'app o inserito a mano (dadi fisici).
- Il backend non tira dadi: riceve i risultati quando servono per aggiornare lo stato (es. dadi vita,
  Recuperare energie) e controlla solo che siano nei limiti del dado.
- Vantaggio e svantaggio: 2d20, si tiene il migliore o il peggiore; se ci sono entrambi si annullano.
- Il frontend suggerisce vantaggio e svantaggio in base a condizioni, indebolimento ed effetti attivi.

### Economia del turno

- Movimento fino alla velocità effettiva, divisibile tra le azioni; terreno difficile e rialzarsi da
  prono costano movimento extra.
- Un'azione, un'azione bonus (solo se un privilegio o un incantesimo la concede), un'interazione
  gratuita con un oggetto, una reazione per round (si recupera all'inizio del proprio turno).
- Azioni sempre disponibili: Attacco, Lanciare un incantesimo, Scatto, Disimpegno, Schivata, Aiuto,
  Nascondersi, Preparare, Cercare, Usare un oggetto. Lotta e Spinta sostituiscono un attacco.
- Reazioni sempre disponibili: attacco di opportunità, azione preparata.
- Se nel turno si lancia un incantesimo come azione bonus, l'unico altro incantesimo ammesso è un
  trucchetto con tempo di lancio di un'azione.

### Attacchi

- Tiro per colpire: d20 + modificatore della caratteristica + competenza (se competente) + bonus
  magico + altri bonus dei privilegi (es. stile di combattimento Tiro).
- Critico con 20 naturale (19–20 o 18–20 con i privilegi del Campione): si raddoppiano i dadi di
  danno, non i bonus fissi. Con 1 naturale l'attacco manca sempre.
- Danni: dadi dell'arma + modificatore della caratteristica + bonus magico + bonus dei privilegi (es.
  Ira, Duellare); dadi extra dei privilegi (es. Attacco furtivo, Attacchi selvaggi, Critico brutale).
- Combattimento con due armi: attacco bonus con un'arma leggera, senza modificatore positivo ai danni
  (salvo lo stile di combattimento dedicato).
- Il numero di attacchi per azione Attacco dipende da Attacco extra.

### Danni e punti ferita (applicati dal backend)

- **Subire danni**: l'utente indica quantità, tipo ed eventuale critico. L'ordine è: immunità
  (danno 0), resistenza (metà, per difetto) o vulnerabilità (doppio), poi PF temporanei, poi PF.
  Tiri salvezza, Eludere e Schivata prodigiosa sono già applicati dal frontend alla quantità inviata.
- **Danno massiccio**: se il danno che resta dopo essere scesi a 0 PF è almeno pari a maxHpEffettivo,
  il personaggio muore.
- **A 0 PF**: il personaggio è privo di sensi. Ogni danno subito a 0 PF conta come un fallimento dei
  tiri contro la morte (due se critico); se il danno è almeno pari a maxHpEffettivo, muore.
- **Tenacia implacabile** (mezzorco): quando scende a 0 PF senza morire sul colpo, se il privilegio è
  disponibile e l'utente lo sceglie, resta a 1 PF; si recupera con il riposo lungo.
- **Cure**: non superano maxHpEffettivo. Una cura a 0 PF fa riprendere coscienza e azzera i tiri
  contro la morte. Un personaggio morto non si cura.
- **PF temporanei**: non si sommano; l'utente sceglie se tenere i vecchi o i nuovi. I danni li
  consumano per primi.
- **Concentrazione**: quando il personaggio concentrato subisce danni, il frontend chiede un TS su
  Costituzione con CD = max(10, ⌊danno / 2⌋); se fallisce, la concentrazione termina.

### Tiri contro la morte (a 0 PF)

- CD 10: 10 o più è un successo, meno di 10 un fallimento.
- 20 naturale: il personaggio torna a 1 PF e riprende coscienza. 1 naturale: due fallimenti.
- 3 successi: stabile (resta a 0 PF, non tira più). 3 fallimenti: morto.
- Stabilizzare (es. prova di Medicina CD 10 di un alleato): il personaggio diventa stabile.
- Riportare in vita (es. un incantesimo): il personaggio torna a 1 PF, i tiri contro la morte e lo
  stato di morte si azzerano.

### Condizioni e indebolimento

- Le 14 condizioni SRD si attivano e disattivano a mano. Il backend le usa nei calcoli (es. velocità
  0 per afferrato e trattenuto) e il frontend per suggerire vantaggio e svantaggio.
- Incapacitato, paralizzato, pietrificato, stordito e privo di sensi interrompono la concentrazione.
- Indebolimento: 1 svantaggio ai check; 2 velocità dimezzata; 3 svantaggio a tiri per colpire e TS;
  4 PF massimi dimezzati; 5 velocità 0; 6 morte. Gli effetti si sommano.

### Incantesimi

- Lanciare un incantesimo consuma uno slot di livello pari o superiore al suo (i trucchetti no).
  Gli incantesimi rituali si possono lanciare senza slot se la classe lo consente.
- Gli slot del patto del warlock sono tutti dello stesso livello e si recuperano anche con il riposo
  breve. Arcano mistico (warlock dall'11°) consente un incantesimo per livello 6–9 una volta per
  riposo lungo, senza slot.
- Lanciare un incantesimo a concentrazione termina la concentrazione precedente.
- Danni e cure degli incantesimi si calcolano dai dati SRD (dadi per livello dello slot o, per i
  trucchetti, per livello del personaggio). Gli effetti sui bersagli non vengono applicati.

### Privilegi automatizzati

- I privilegi di classe, sottoclasse SRD e razza che servono in combattimento sono automatizzati:
  usi massimi, costo in azioni, recupero ed effetti sui calcoli (es. Ira: bonus ai danni e resistenze).
- L'elenco completo, con livello, costo, risorsa, recupero ed effetto di ogni privilegio, è qui
  sotto, per classe e razza.
- I privilegi senza effetti calcolabili vengono mostrati con la loro descrizione.
- Le opzioni disponibili e le azioni per usare risorse ed effetti attivi (es. attivare l'Ira, Magia
  flessibile) entrano in `api.yaml` insieme a questo elenco, nella fase dei privilegi.

#### Come leggere l'elenco

Ogni classe ha una tabella con i privilegi SRD della classe e della sua sottoclasse; le razze hanno
una tabella comune.

| Colonna    | Significato                                                                                   |
| ---------- | --------------------------------------------------------------------------------------------- |
| Privilegio | chiave SRD (`srd_features`); per le razze il nome del tratto                                  |
| Liv.       | livello di classe da cui il personaggio lo ha                                                 |
| Tipo       | PASSIVO: cambia i calcoli senza azioni (es. Difesa senza armatura) · RISORSA: definisce una risorsa usata da altri privilegi · USO: applica subito il suo effetto (es. Recuperare energie) · EFFETTO: si attiva, dura più turni e cambia i calcoli finché è attivo, salvato in `activeEffects` (es. Ira) · DESCRITTIVO: solo mostrato con la descrizione SRD |
| Costo      | `ActionCost`: ACTION, BONUS_ACTION, REACTION, FREE, PASSIVE                                   |
| Risorsa    | chiave (`CatalogKey`) e massimo per livello; — se senza limite                                |
| Recupero   | SHORT_REST (vale anche il riposo lungo), LONG_REST, —                                         |

Sotto ogni tabella, i privilegi USO ed EFFETTO hanno le loro regole: dati richiesti, casi rifiutati
(`422`), cosa cambia nello stato salvato, quando terminano.

Regole comuni:

- Un privilegio con costo ACTION, BONUS_ACTION o REACTION richiede un personaggio cosciente (non
  morto, PF > 0, senza la condizione privo di sensi), altrimenti `422`, come per il lancio di
  incantesimi.
- Senza usi rimasti della risorsa: `422`.
- Le chiavi di risorse ed effetti sono in maiuscolo e di norma riprendono il nome del privilegio;
  una risorsa e un effetto possono avere la stessa chiave (es. `RAGE`).
- Una risorsa senza limite a un certo livello (es. Ira al 20°) non compare in `resources` e non si
  consuma.
- I valori per livello (usi, bonus, punti) vengono dalle tabelle di classe dei dati SRD.

#### Barbaro

| Privilegio | Liv. | Tipo    | Costo        | Risorsa                                                           | Recupero  |
| ---------- | ---- | ------- | ------------ | ----------------------------------------------------------------- | --------- |
| rage       | 1    | EFFETTO | BONUS_ACTION | RAGE: 2 (liv. 1), 3 (3), 4 (6), 5 (12), 6 (17), senza limite (20) | LONG_REST |

**Ira** (`rage`, effetto `RAGE`)

- Attivazione: consuma un uso di RAGE e termina la concentrazione; `422` se l'Ira è già attiva.
- Effetti, solo se `armorWorn` ≠ HEAVY (con l'armatura pesante l'Ira si attiva ma non dà benefici):
  - bonus ai danni negli attacchi in mischia con FOR (attacchi MELEE con `ability` STR e colpo
    senz'armi): +2 (liv. 1–8), +3 (9–15), +4 (16–20);
  - resistenza a contundente, perforante e tagliente, nelle difese e nei danni applicati;
  - vantaggio a prove e TS di FOR: lo suggerisce il frontend, come per le condizioni.
- Con l'Ira attiva non si lanciano incantesimi (`422` su `spell-casts`).
- Termina a richiesta, a 0 PF, alla morte e con il riposo lungo. La fine per un turno senza
  attaccare né subire danni la decide l'utente, perché il turno non è salvato.

#### Guerriero

| Privilegio  | Liv. | Tipo | Costo        | Risorsa        | Recupero   |
| ----------- | ---- | ---- | ------------ | -------------- | ---------- |
| second-wind | 1    | USO  | BONUS_ACTION | SECOND_WIND: 1 | SHORT_REST |

**Recuperare energie** (`second-wind`)

- Dato richiesto: il risultato del d10, tra 1 e 10 (`400` fuori dai limiti).
- Cura il risultato più il livello, con le regole delle cure (fino ai PF massimi effettivi).

#### Stregone

| Privilegio                             | Liv. | Tipo    | Costo        | Risorsa                         | Recupero  |
| -------------------------------------- | ---- | ------- | ------------ | ------------------------------- | --------- |
| font-of-magic                          | 2    | RISORSA | PASSIVE      | SORCERY_POINTS: pari al livello | LONG_REST |
| flexible-casting-creating-spell-slots  | 2    | USO     | BONUS_ACTION | SORCERY_POINTS                  | —         |
| flexible-casting-converting-spell-slot | 2    | USO     | BONUS_ACTION | uno slot incantesimo            | —         |

**Magia flessibile**

- Creare uno slot: dato richiesto il livello, tra 1 e 5; costa 2, 3, 5, 6 o 7 punti stregoneria
  (dal 1° al 5° livello) e aggiunge 1 a `extraSpellSlots` di quel livello. `422` se i punti non
  bastano.
- Convertire uno slot: dato richiesto il livello dello slot; spende uno slot libero di quel livello
  e recupera tanti punti quanto il livello, senza superare il massimo (i punti in eccesso si
  perdono). `422` se non c'è uno slot libero.
- Gli slot creati spariscono con il riposo lungo (vedi "Riposi").

### Riposi

- **Riposo breve**: l'utente può spendere dadi vita; per ognuno recupera il risultato del dado più il
  modificatore di Costituzione, minimo 0 [D]. Si recuperano le risorse con recupero breve e gli slot
  del patto. Recupero arcano (mago) e Recupero naturale (druido della Terra) recuperano slot una volta
  per riposo lungo, fino al limite del privilegio.
- **Riposo lungo**: richiede almeno 1 PF. PF al massimo, PF temporanei a 0, recupero di dadi vita
  spesi pari alla metà dei dadi totali (minimo 1), tutti gli slot e tutte le risorse, slot extra
  azzerati, indebolimento ridotto di 1, tiri contro la morte azzerati, fine della concentrazione e
  degli effetti attivi.

## Dati di riferimento SRD

- Fonte: dataset `5e-database` (cartella `packages/5e-database/src/2014/en` del repository
  `5e-bits/5e-srd-api`), a un commit fissato. Contiene incantesimi, classi, sottoclassi, privilegi,
  tabelle per livello, razze, sottorazze, tratti e armi dell'SRD 5.1.
- I dati vengono importati con uno script e salvati in tabelle in sola lettura tramite migrazioni
  Flyway. Non si modificano a mano: un aggiornamento è una nuova migrazione.
- I testi restano in inglese, come nell'SRD. Nomi e descrizioni non vengono tradotti.
- Il contenuto SRD 5.1 è sotto licenza CC-BY-4.0; il dataset sotto licenza MIT. L'app e il
  repository riportano le due attribuzioni.
- Tutti gli utenti autenticati possono leggere i dati di riferimento.

## Permessi

| Azione                                                        | Proprietario PG | DM della campagna del PG | Altro giocatore della stessa campagna | Altro utente |
| ------------------------------------------------------------- | --------------- | ------------------------ | ------------------------------------- | ------------ |
| Leggere scheda personaggio (incluso stato di combattimento)   | sì              | sì                       | sì in sola lettura                    | no           |
| Modificare scheda personaggio (attacchi, incantesimi, privilegi personalizzati inclusi) | sì | no          | no                                    | no           |
| Eliminare personaggio                                         | sì              | no                       | no                                    | no           |
| Azioni di combattimento e riposi (danni, cure, slot, risorse) | sì              | no                       | no                                    | no           |
| Leggere campagna (titolo, partecipanti)                       | —               | sì                       | sì                                    | no           |
| Modificare/eliminare campagna                                 | —               | sì                       | no                                    | no           |
| Vedere/rigenerare inviteCode                                  | —               | sì                       | no                                    | no           |
| Rimuovere un personaggio dalla campagna                       | sì (il proprio) | sì                       | no                                    | no           |

I dati di riferimento SRD sono leggibili da qualsiasi utente autenticato.

## Fuori scope (v1)

- Multiclasse.
- Contenuti non presenti nell'SRD 5.1: si inseriscono solo come privilegi personalizzati, senza
  effetti automatici.
- Mostri, incontri e bersagli: gli effetti di attacchi e incantesimi sui bersagli non vengono
  applicati; Forma selvatica traccia usi e durata ma non le statistiche della bestia.
- Iniziativa condivisa del party, turni gestiti dal DM, aggiornamenti in tempo reale.
- Calcolo della CA dall'equipaggiamento (la CA resta inserita dall'utente), oggetti magici, catalogo
  dell'equipaggiamento oltre alle armi, talenti, background, ingombro.
- Aumento automatico dei PF massimi e dei punteggi di caratteristica salendo di livello.
- Traduzione dei testi SRD.
