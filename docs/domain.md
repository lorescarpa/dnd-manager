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
| armorWorn                | enum ArmorCategory       | NONE, LIGHT, MEDIUM, HEAVY; default NONE         | serve solo alle condizioni dei privilegi (es. Movimento veloce)                 |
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
| savingThrow(X)       | abilityModifier(X) + (competente in X ? proficiencyBonus : 0) + bonus dei privilegi (vedi sotto) |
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

Tiri salvezza:

- competente in X: X ∈ savingThrowProficiencies, oppure una competenza data dai privilegi, calcolata
  e non salvata (Mente sfuggente del ladro: SAG; Anima adamantina del monaco: tutti i TS);
- bonus dei privilegi: Aura di protezione del paladino, mod. CAR (minimo + 1) se è cosciente.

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
  incantesimi di qualsiasi lista con Segreti magici. Oltre ai limiti:
  - il druido del Circolo della Terra ha un trucchetto in più dal 2° livello;
  - il warlock con il Patto del tomo sceglie 3 trucchetti di qualsiasi lista;
  - il warlock con la supplica Book of Ancient Secrets sceglie rituali di qualsiasi lista, di
    livello non superiore a ⌈livello / 2⌉, che può lanciare solo come rituali. Un rituale fuori
    dalla lista del warlock conta come rituale del libro; uno della lista è un incantesimo
    conosciuto normale;
  - il warlock sceglie un incantesimo da warlock per ogni livello di Arcano mistico (6° dall'11°
    livello, 7° dal 13°, 8° dal 15°, 9° dal 17°), che si lancia solo con Arcano mistico.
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
- **Ira implacabile e Tenacia implacabile insieme**: si prova prima Ira implacabile; Tenacia
  implacabile si usa solo se il TS fallisce. `relentlessRageSave` e `useRelentlessEndurance` non danno
  errore se il personaggio non scende a 0 PF o il privilegio è esaurito: `relentlessRageUsed` e
  `relentlessEnduranceUsed` dicono se sono serviti. `422` se il personaggio non ha il privilegio.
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
una tabella comune, con la colonna Razza in più.

| Colonna    | Significato                                                                                                                                                                                                                                                                                                                                             |
| ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Privilegio | chiave SRD (`srd_features`); per le razze il nome del tratto                                                                                                                                                                                                                                                                                            |
| Liv.       | livello di classe da cui il personaggio lo ha (per le razze, livello del personaggio)                                                                                                                                                                                                                                                                   |
| Tipo       | PASSIVO: cambia i calcoli senza azioni (es. Movimento veloce) · RISORSA: definisce una risorsa usata da altri privilegi · USO: applica subito il suo effetto (es. Recuperare energie) · EFFETTO: si attiva, dura più turni e cambia i calcoli finché è attivo, salvato in `activeEffects` (es. Ira) · DESCRITTIVO: solo mostrato con la descrizione SRD |
| Costo      | `ActionCost`: ACTION, BONUS_ACTION, REACTION, FREE, PASSIVE                                                                                                                                                                                                                                                                                             |
| Risorsa    | chiave (`CatalogKey`) e massimo per livello; — se senza limite                                                                                                                                                                                                                                                                                          |
| Recupero   | SHORT_REST (vale anche il riposo lungo), LONG_REST, —                                                                                                                                                                                                                                                                                                   |

Sotto ogni tabella ci sono le regole dei privilegi PASSIVO, USO ed EFFETTO: cosa calcolano, dati
richiesti, casi rifiutati (`422`), cosa cambia nello stato salvato, quando terminano.

Regole comuni:

- Un privilegio con costo ACTION, BONUS_ACTION o REACTION richiede un personaggio cosciente (non
  morto, PF > 0, senza la condizione privo di sensi), altrimenti `422`, come per il lancio di
  incantesimi.
- Un personaggio morto non usa privilegi (`422`).
- Senza usi rimasti della risorsa: `422`.
- Le chiavi di risorse ed effetti sono in maiuscolo e di norma riprendono il nome del privilegio;
  una risorsa e un effetto possono avere la stessa chiave (es. `RAGE`).
- Una risorsa senza limite a un certo livello (es. Ira al 20°) non compare in `resources` e non si
  consuma.
- I valori per livello (usi, bonus, punti, dadi) vengono dalle tabelle di classe dei dati SRD.
- L'utente può impostare a mano gli usi spesi di una risorsa, come per i privilegi personalizzati:
  serve a correggere errori e per i casi non automatizzati (es. Sé perfetto del monaco).
- Vantaggi, svantaggi e azioni che valgono solo per il turno (es. Attacco irruento) restano
  DESCRITTIVI: li suggerisce il frontend, perché lo stato del turno non è salvato. Lo stesso vale
  per i dadi extra una volta per turno (es. Attacco furtivo), che il client aggiunge al tiro.
- La CA è inserita dall'utente: i privilegi che la cambiano (es. Difesa senza armatura, stile
  Defense) sono DESCRITTIVI.
- Non compaiono nelle tabelle perché già gestiti dalla scheda: aumenti dei punteggi di
  caratteristica (punteggi inseriti dall'utente), scelta della sottoclasse e segnaposto "… feature"
  (`subclass`), incantesimi e incantesimi del giuramento (`spells`), Maestria (`skillExpertise`),
  scelte di stili di combattimento, nemici prescelti ed esploratore naturale (`featureChoices`).

#### Barbaro

| Privilegio                              | Liv.      | Tipo        | Costo        | Risorsa                                                           | Recupero   |
| --------------------------------------- | --------- | ----------- | ------------ | ----------------------------------------------------------------- | ---------- |
| rage                                    | 1         | EFFETTO     | BONUS_ACTION | RAGE: 2 (liv. 1), 3 (3), 4 (6), 5 (12), 6 (17), senza limite (20) | LONG_REST  |
| barbarian-unarmored-defense             | 1         | DESCRITTIVO | PASSIVE      | —                                                                 | —          |
| reckless-attack                         | 2         | DESCRITTIVO | FREE         | —                                                                 | —          |
| danger-sense                            | 2         | DESCRITTIVO | PASSIVE      | —                                                                 | —          |
| frenzy                                  | 3         | EFFETTO     | con l'Ira    | —                                                                 | —          |
| barbarian-extra-attack                  | 5         | PASSIVO     | PASSIVE      | —                                                                 | —          |
| fast-movement                           | 5         | PASSIVO     | PASSIVE      | —                                                                 | —          |
| mindless-rage                           | 6         | DESCRITTIVO | PASSIVE      | —                                                                 | —          |
| feral-instinct                          | 7         | DESCRITTIVO | PASSIVE      | —                                                                 | —          |
| brutal-critical-1-die, -2-dice, -3-dice | 9, 13, 17 | PASSIVO     | PASSIVE      | —                                                                 | —          |
| intimidating-presence                   | 10        | DESCRITTIVO | ACTION       | —                                                                 | —          |
| relentless-rage                         | 11        | USO         | con i danni  | RELENTLESS_RAGE: contatore degli usi                              | SHORT_REST |
| retaliation                             | 14        | DESCRITTIVO | REACTION     | —                                                                 | —          |
| persistent-rage                         | 15        | DESCRITTIVO | PASSIVE      | —                                                                 | —          |
| indomitable-might                       | 18        | DESCRITTIVO | PASSIVE      | —                                                                 | —          |
| primal-champion                         | 20        | DESCRITTIVO | PASSIVE      | —                                                                 | —          |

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

**Frenesia** (`frenzy`, Berserker dal 3°, effetto `FRENZY`)

- Si sceglie attivando l'Ira (dato `frenzy`); l'attacco in mischia come azione bonus compare tra le
  opzioni finché dura.
- Quando l'Ira finisce, indebolimento + 1 con le sue regole (a 6 il personaggio muore). Se l'Ira
  finisce con il riposo lungo, il + 1 si applica prima della riduzione di 1 del riposo; se porta
  l'indebolimento a 6 il personaggio muore e il resto del riposo non si applica.
- La fine della sola `FRENZY` (`DELETE`) è una correzione manuale: l'Ira resta attiva e
  l'indebolimento non cambia.

**Altri privilegi**

- Attacco extra: 2 attacchi per azione Attacco.
- Movimento veloce: velocità + 10 ft se `armorWorn` ≠ HEAVY.
- Critico brutale: 1, 2 o 3 dadi dell'arma in più nei critici degli attacchi in mischia.
- Ira implacabile: se scende a 0 PF con l'Ira attiva senza morire sul colpo, il frontend chiede un
  TS su COS con CD 10 + 5 × usi dall'ultimo riposo (CD mostrata nella scheda). Il risultato arriva
  con i danni (`relentlessRageSave`, come `useRelentlessEndurance`): se è almeno pari alla CD il
  barbaro resta a 1 PF. Il contatore aumenta comunque e si azzera con il riposo breve o lungo.
- Campione primordiale: come per gli aumenti di caratteristica, l'utente aggiorna i punteggi (fino
  a 24).

#### Bardo

| Privilegio                             | Liv.         | Tipo        | Costo            | Risorsa                              | Recupero                     |
| -------------------------------------- | ------------ | ----------- | ---------------- | ------------------------------------ | ---------------------------- |
| bardic-inspiration-d6, -d8, -d10, -d12 | 1, 5, 10, 15 | USO         | BONUS_ACTION     | BARDIC_INSPIRATION: max(1, mod. CAR) | LONG_REST; SHORT_REST dal 5° |
| jack-of-all-trades                     | 2            | PASSIVO     | PASSIVE          | —                                    | —                            |
| song-of-rest-d6, -d8, -d10, -d12       | 2, 9, 13, 17 | PASSIVO     | nel riposo breve | —                                    | —                            |
| bonus-proficiencies                    | 3            | DESCRITTIVO | PASSIVE          | —                                    | —                            |
| cutting-words                          | 3            | USO         | REACTION         | 1 BARDIC_INSPIRATION                 | —                            |
| font-of-inspiration                    | 5            | PASSIVO     | PASSIVE          | —                                    | —                            |
| countercharm                           | 6            | DESCRITTIVO | ACTION           | —                                    | —                            |
| peerless-skill                         | 14           | USO         | FREE             | 1 BARDIC_INSPIRATION                 | —                            |
| superior-inspiration                   | 20           | DESCRITTIVO | PASSIVE          | —                                    | —                            |

- Ispirazione bardica, Parole taglienti e Abilità impareggiabile consumano un uso; il dado (d6, d8
  dal 5°, d10 dal 10°, d12 dal 15°) è mostrato nella scheda.
- Factotum: vedi "Bonus di competenza di un'abilità".
- Fonte d'ispirazione: dal 5° l'ispirazione si recupera anche con il riposo breve.
- Canto di riposo: nel riposo breve, chi spende almeno un dado vita cura in più il risultato del
  dado del bardo. Il bardo può essere un altro personaggio del gruppo, quindi il risultato arriva
  come dato del riposo (`songOfRestRoll`, tra 1 e 12) senza controllare il tipo di dado. `400` se
  nessun dado vita è speso.
- Competenze bonus: le aggiunge l'utente alle competenze della scheda.
- Ispirazione superiore: l'utente recupera l'uso impostando a mano gli usi spesi.

#### Chierico

| Privilegio                                           | Liv.             | Tipo        | Costo   | Risorsa                                | Recupero   |
| ---------------------------------------------------- | ---------------- | ----------- | ------- | -------------------------------------- | ---------- |
| disciple-of-life                                     | 1                | PASSIVO     | PASSIVE | —                                      | —          |
| bonus-proficiency                                    | 1                | DESCRITTIVO | PASSIVE | —                                      | —          |
| channel-divinity-1-rest, -2-rest, -3-rest            | 2, 6, 18         | RISORSA     | PASSIVE | CHANNEL_DIVINITY: 1 (2), 2 (6), 3 (18) | SHORT_REST |
| channel-divinity-turn-undead                         | 2                | USO         | ACTION  | 1 CHANNEL_DIVINITY                     | —          |
| channel-divinity-preserve-life                       | 2                | USO         | ACTION  | 1 CHANNEL_DIVINITY                     | —          |
| destroy-undead-cr-1-2-or-below … cr-4-or-below       | 5, 8, 11, 14, 17 | DESCRITTIVO | PASSIVE | —                                      | —          |
| blessed-healer                                       | 6                | DESCRITTIVO | PASSIVE | —                                      | —          |
| divine-strike                                        | 8                | PASSIVO     | PASSIVE | —                                      | —          |
| divine-intervention, divine-intervention-improvement | 10, 20           | DESCRITTIVO | ACTION  | —                                      | —          |
| supreme-healing                                      | 17               | PASSIVO     | PASSIVE | —                                      | —          |

- Discepolo della vita: negli incantesimi di 1° livello o superiore che curano, la cura del
  `SpellEffect` ha + 2 + il livello di lancio.
- Guarigione suprema: i dadi di cura degli incantesimi sono al massimo; nel `SpellEffect`
  diventano un valore fisso.
- Preservare la vita: dato richiesto i PF che il chierico assegna a sé stesso. La distribuzione
  del totale (5 × livello) agli altri la gestisce l'utente; il backend cura il chierico solo fino a
  metà dei suoi PF massimi effettivi. `422` se i PF chiesti superano 5 × livello.
- Scacciare non morti consuma l'uso; la CD è quella degli incantesimi. La soglia di Distruggere non
  morti è descrittiva.
- Colpo divino: 1d8 radiosi (2d8 dal 14°) mostrati sugli attacchi con arma; il client li aggiunge
  una volta per turno.
- Guaritore benedetto: il frontend propone la cura di 2 + livello dell'incantesimo quando il
  chierico cura un'altra creatura.
- Intervento divino: il tiro di d100 e l'attesa di 7 giorni li gestiscono l'utente e il frontend.

#### Druido

| Privilegio                                                         | Liv.    | Tipo        | Costo            | Risorsa                          | Recupero   |
| ------------------------------------------------------------------ | ------- | ----------- | ---------------- | -------------------------------- | ---------- |
| druidic                                                            | 1       | DESCRITTIVO | PASSIVE          | —                                | —          |
| wild-shape-cr-1-4-…, wild-shape-cr-1-2-…, wild-shape-cr-1-or-below | 2, 4, 8 | EFFETTO     | ACTION           | WILD_SHAPE: 2; senza limite (20) | SHORT_REST |
| natural-recovery                                                   | 2       | USO         | nel riposo breve | NATURAL_RECOVERY: 1              | LONG_REST  |
| druid-lands-stride                                                 | 6       | DESCRITTIVO | PASSIVE          | —                                | —          |
| natures-ward                                                       | 10      | PASSIVO     | PASSIVE          | —                                | —          |
| natures-sanctuary                                                  | 14      | DESCRITTIVO | PASSIVE          | —                                | —          |
| druid-timeless-body                                                | 18      | DESCRITTIVO | PASSIVE          | —                                | —          |
| beast-spells                                                       | 18      | PASSIVO     | PASSIVE          | —                                | —          |
| archdruid                                                          | 20      | PASSIVO     | PASSIVE          | —                                | —          |

- Forma selvatica (effetto `WILD_SHAPE`): le statistiche della bestia sono fuori scope; i PF della
  bestia li gestisce l'utente e, quando la forma scende a 0 PF, i danni in eccesso si inviano con le
  normali azioni di danno. Con l'effetto attivo non si lanciano incantesimi (`422`), salvo con
  Incantesimi bestiali. Termina a richiesta, a 0 PF, alla morte e con il riposo lungo. Arcidruido:
  usi senza limite.
- Recupero naturale: è lo `slotRecovery` del riposo breve, una volta per riposo lungo. La somma dei
  livelli non supera ⌈livello / 2⌉, nessuno slot di 6° livello o superiore, solo slot spesi;
  altrimenti `422`. Ogni livello compare una sola volta nella richiesta (`400`).
- Protezione della natura: immunità ai danni da veleno.
- Il trucchetto bonus e gli incantesimi del circolo seguono la regola "Incantesimi del personaggio".

#### Guerriero

| Privilegio                                   | Liv.      | Tipo        | Costo        | Risorsa                            | Recupero   |
| -------------------------------------------- | --------- | ----------- | ------------ | ---------------------------------- | ---------- |
| second-wind                                  | 1         | USO         | BONUS_ACTION | SECOND_WIND: 1                     | SHORT_REST |
| fighter-fighting-style-archery               | 1         | PASSIVO     | PASSIVE      | —                                  | —          |
| fighter-fighting-style-defense               | 1         | DESCRITTIVO | PASSIVE      | —                                  | —          |
| fighter-fighting-style-dueling               | 1         | PASSIVO     | PASSIVE      | —                                  | —          |
| fighter-fighting-style-great-weapon-fighting | 1         | DESCRITTIVO | PASSIVE      | —                                  | —          |
| fighter-fighting-style-protection            | 1         | DESCRITTIVO | REACTION     | —                                  | —          |
| fighter-fighting-style-two-weapon-fighting   | 1         | PASSIVO     | PASSIVE      | —                                  | —          |
| action-surge-1-use, -2-uses                  | 2, 17     | USO         | FREE         | ACTION_SURGE: 1 (2), 2 (17)        | SHORT_REST |
| improved-critical, superior-critical         | 3, 15     | PASSIVO     | PASSIVE      | —                                  | —          |
| extra-attack-1, -2, -3                       | 5, 11, 20 | PASSIVO     | PASSIVE      | —                                  | —          |
| remarkable-athlete                           | 7         | PASSIVO     | PASSIVE      | —                                  | —          |
| indomitable-1-use, -2-uses, -3-uses          | 9, 13, 17 | USO         | FREE         | INDOMITABLE: 1 (9), 2 (13), 3 (17) | LONG_REST  |
| survivor                                     | 18        | DESCRITTIVO | PASSIVE      | —                                  | —          |

**Recuperare energie** (`second-wind`)

- Dato richiesto: il risultato del d10, tra 1 e 10 (`400` fuori dai limiti).
- Cura il risultato più il livello, con le regole delle cure (fino ai PF massimi effettivi).

**Stili di combattimento** (valgono anche per le opzioni equivalenti di ranger e paladino)

- Archery: + 2 per colpire negli attacchi RANGED.
- Dueling: + 2 ai danni negli attacchi in mischia senza TWO_HANDED, non nel danno versatile. Che
  l'altra mano sia libera lo controlla l'utente.
- Two-Weapon Fighting: l'attacco con la seconda arma (LIGHT, in mischia) somma il modificatore ai
  danni.
- Great Weapon Fighting: il frontend può applicarlo al tiro dei dadi.

**Altri privilegi**

- Azione impetuosa e Indomito consumano solo l'uso: l'azione in più e il ritiro del TS li gestisce
  il frontend.
- Critico migliorato e superiore: critico da 19 (3°) e da 18 (15°).
- Attacco extra: 2 attacchi per azione Attacco (5°), 3 (11°), 4 (20°).
- Atleta straordinario: vedi "Bonus di competenza di un'abilità".
- Sopravvissuto: il frontend propone all'inizio del turno una cura di 5 + mod. COS se i PF sono tra
  1 e la metà dei PF massimi effettivi.

#### Ladro

| Privilegio        | Liv. | Tipo        | Costo        | Risorsa           | Recupero   |
| ----------------- | ---- | ----------- | ------------ | ----------------- | ---------- |
| sneak-attack      | 1    | PASSIVO     | PASSIVE      | —                 | —          |
| thieves-cant      | 1    | DESCRITTIVO | PASSIVE      | —                 | —          |
| cunning-action    | 2    | DESCRITTIVO | BONUS_ACTION | —                 | —          |
| fast-hands        | 3    | DESCRITTIVO | BONUS_ACTION | —                 | —          |
| second-story-work | 3    | DESCRITTIVO | PASSIVE      | —                 | —          |
| uncanny-dodge     | 5    | DESCRITTIVO | REACTION     | —                 | —          |
| rogue-evasion     | 7    | DESCRITTIVO | PASSIVE      | —                 | —          |
| supreme-sneak     | 9    | DESCRITTIVO | PASSIVE      | —                 | —          |
| reliable-talent   | 11   | DESCRITTIVO | PASSIVE      | —                 | —          |
| use-magic-device  | 13   | DESCRITTIVO | PASSIVE      | —                 | —          |
| blindsense        | 14   | DESCRITTIVO | PASSIVE      | —                 | —          |
| slippery-mind     | 15   | PASSIVO     | PASSIVE      | —                 | —          |
| thiefs-reflexes   | 17   | DESCRITTIVO | PASSIVE      | —                 | —          |
| elusive           | 18   | DESCRITTIVO | PASSIVE      | —                 | —          |
| stroke-of-luck    | 20   | USO         | FREE         | STROKE_OF_LUCK: 1 | SHORT_REST |

- Attacco furtivo: ⌈livello / 2⌉ d6, mostrati sugli attacchi con FINESSE o RANGED; il client li
  aggiunge una volta per turno.
- Mente sfuggente: competenza nei TS di SAG.
- Elusione e Schivata prodigiosa: le applica il frontend alla quantità di danno (vedi "Danni e punti
  ferita").
- Colpo di fortuna consuma solo l'uso.

#### Mago

| Privilegio          | Liv. | Tipo        | Costo            | Risorsa                          | Recupero  |
| ------------------- | ---- | ----------- | ---------------- | -------------------------------- | --------- |
| arcane-recovery     | 1    | USO         | nel riposo breve | ARCANE_RECOVERY: 1               | LONG_REST |
| evocation-savant    | 2    | DESCRITTIVO | PASSIVE          | —                                | —         |
| sculpt-spells       | 2    | DESCRITTIVO | PASSIVE          | —                                | —         |
| potent-cantrip      | 6    | DESCRITTIVO | PASSIVE          | —                                | —         |
| empowered-evocation | 10   | PASSIVO     | PASSIVE          | —                                | —         |
| overchannel         | 14   | USO         | nel lancio       | OVERCHANNEL: contatore degli usi | LONG_REST |
| spell-mastery       | 18   | DESCRITTIVO | PASSIVE          | —                                | —         |
| signature-spell     | 20   | DESCRITTIVO | PASSIVE          | —                                | —         |

- Recupero arcano: stesse regole del Recupero naturale del druido.
- Invocazione potenziata: negli incantesimi di scuola Evocazione del mago, il mod. INT si somma
  alla prima voce di danno del `SpellEffect`.
- Sovraccarico: si chiede con il lancio (`overchannel`, incantesimi di livello 1–5 che fanno danni)
  e i dadi di danno sono al massimo. Dal secondo uso prima del riposo lungo, la risposta indica
  anche i dadi necrotici che il mago subisce (2d12 per livello dell'incantesimo, + 1d12 per livello
  a ogni uso successivo), che il frontend applica con l'azione di danno. Il livello è quello di
  lancio.
- Maestria negli incantesimi e Incantesimo distintivo richiedono scelte di incantesimi che il
  catalogo non ha: sono descrittivi e l'utente corregge a mano slot e risorse.

#### Monaco

| Privilegio                                         | Liv. | Tipo          | Costo         | Risorsa                   | Recupero   |
| -------------------------------------------------- | ---- | ------------- | ------------- | ------------------------- | ---------- |
| monk-unarmored-defense                             | 1    | DESCRITTIVO   | PASSIVE       | —                         | —          |
| martial-arts                                       | 1    | PASSIVO       | PASSIVE       | —                         | —          |
| ki                                                 | 2    | RISORSA       | PASSIVE       | KI: pari al livello       | SHORT_REST |
| flurry-of-blows, patient-defense, step-of-the-wind | 2    | USO           | BONUS_ACTION  | 1 KI                      | —          |
| unarmored-movement-1, -2                           | 2, 9 | PASSIVO       | PASSIVE       | —                         | —          |
| deflect-missiles                                   | 3    | USO           | REACTION      | 1 KI, solo per rilanciare | —          |
| open-hand-technique                                | 3    | DESCRITTIVO   | PASSIVE       | —                         | —          |
| slow-fall                                          | 4    | DESCRITTIVO   | REACTION      | —                         | —          |
| monk-extra-attack                                  | 5    | PASSIVO       | PASSIVE       | —                         | —          |
| stunning-strike                                    | 5    | USO           | FREE          | 1 KI                      | —          |
| ki-empowered-strikes                               | 6    | DESCRITTIVO   | PASSIVE       | —                         | —          |
| wholeness-of-body                                  | 6    | USO           | ACTION        | WHOLENESS_OF_BODY: 1      | LONG_REST  |
| monk-evasion                                       | 7    | DESCRITTIVO   | PASSIVE       | —                         | —          |
| stillness-of-mind                                  | 7    | USO           | ACTION        | —                         | —          |
| purity-of-body                                     | 10   | PASSIVO       | PASSIVE       | —                         | —          |
| tranquility                                        | 11   | DESCRITTIVO   | PASSIVE       | —                         | —          |
| tongue-of-the-sun-and-moon                         | 13   | DESCRITTIVO   | PASSIVE       | —                         | —          |
| diamond-soul                                       | 14   | PASSIVO e USO | FREE (ritiro) | 1 KI per il ritiro        | —          |
| monk-timeless-body                                 | 15   | DESCRITTIVO   | PASSIVE       | —                         | —          |
| quivering-palm                                     | 17   | USO           | ACTION        | 3 KI                      | —          |
| empty-body                                         | 18   | EFFETTO       | ACTION        | 4 KI                      | —          |
| perfect-self                                       | 20   | DESCRITTIVO   | PASSIVE       | —                         | —          |

- Arti marziali, senza armatura e senza scudo: il colpo senz'armi usa la migliore tra FOR e DES e il
  dado delle arti marziali (d4, d6 dal 5°, d8 dall'11°, d10 dal 17°); le armi da monaco
  (`srdWeapon` con la proprietà `monk` del dataset) usano il migliore tra il loro dado e quello
  delle arti marziali. Il colpo senz'armi come azione bonus compare tra le opzioni.
- CD del ki: 8 + bonus di competenza + mod. SAG, mostrata nella scheda.
- Raffica di colpi, Difesa paziente, Passo del vento, Colpo stordente, Palmo vibrante e il rilancio
  di Deviare proiettili consumano solo i punti ki: gli effetti sul turno e sui bersagli li gestisce
  il frontend. La riduzione dei danni di Deviare proiettili la applica il frontend alla quantità.
- Movimento senza armatura, senza armatura e senza scudo: velocità + 10 ft (2°), + 15 (6°), + 20
  (10°), + 25 (14°), + 30 (18°).
- Attacco extra: 2 attacchi per azione Attacco.
- Integrità del corpo: cura 3 × livello, con le regole delle cure.
- Quiete mentale: rimuove le condizioni affascinato e spaventato.
- Purezza del corpo: immunità ai danni da veleno; l'immunità alla condizione avvelenato è
  descrittiva.
- Anima adamantina: competenza in tutti i TS; il ritiro di un TS fallito consuma 1 ki.
- Corpo vuoto: effetto `EMPTY_BODY`, resistenza a tutti i danni tranne forza; la condizione
  invisibile la attiva l'utente. Termina a richiesta, alla morte e con il riposo lungo.
- Sé perfetto: l'utente recupera i 4 ki impostando a mano gli usi spesi.

#### Paladino

| Privilegio                           | Liv. | Tipo        | Costo    | Risorsa                            | Recupero   |
| ------------------------------------ | ---- | ----------- | -------- | ---------------------------------- | ---------- |
| divine-sense                         | 1    | USO         | ACTION   | DIVINE_SENSE: max(0, 1 + mod. CAR) | LONG_REST  |
| lay-on-hands                         | 1    | USO         | ACTION   | LAY_ON_HANDS: 5 × livello, in PF   | LONG_REST  |
| divine-smite                         | 2    | USO         | FREE     | uno slot incantesimo               | —          |
| fighting-style-defense               | 2    | DESCRITTIVO | PASSIVE  | —                                  | —          |
| fighting-style-dueling               | 2    | PASSIVO     | PASSIVE  | —                                  | —          |
| fighting-style-great-weapon-fighting | 2    | DESCRITTIVO | PASSIVE  | —                                  | —          |
| fighting-style-protection            | 2    | DESCRITTIVO | REACTION | —                                  | —          |
| divine-health                        | 3    | DESCRITTIVO | PASSIVE  | —                                  | —          |
| channel-divinity                     | 3    | RISORSA     | PASSIVE  | CHANNEL_DIVINITY: 1                | SHORT_REST |
| channel-divinity-sacred-weapon       | 3    | EFFETTO     | ACTION   | 1 CHANNEL_DIVINITY                 | —          |
| channel-divinity-turn-the-unholy     | 3    | USO         | ACTION   | 1 CHANNEL_DIVINITY                 | —          |
| paladin-extra-attack                 | 5    | PASSIVO     | PASSIVE  | —                                  | —          |
| aura-of-protection                   | 6    | PASSIVO     | PASSIVE  | —                                  | —          |
| aura-of-devotion                     | 7    | DESCRITTIVO | PASSIVE  | —                                  | —          |
| aura-of-courage                      | 10   | DESCRITTIVO | PASSIVE  | —                                  | —          |
| improved-divine-smite                | 11   | PASSIVO     | PASSIVE  | —                                  | —          |
| cleansing-touch                      | 14   | USO         | ACTION   | CLEANSING_TOUCH: max(1, mod. CAR)  | LONG_REST  |
| purity-of-spirit                     | 15   | DESCRITTIVO | PASSIVE  | —                                  | —          |
| aura-improvements                    | 18   | DESCRITTIVO | PASSIVE  | —                                  | —          |
| holy-nimbus                          | 20   | USO         | ACTION   | HOLY_NIMBUS: 1                     | LONG_REST  |

- Imposizione delle mani: dati richiesti i punti da spendere e se il bersaglio è il paladino stesso;
  in quel caso cura i punti spesi con le regole delle cure. `422` se i punti rimasti non bastano.
- Punizione divina: dati richiesti il livello dello slot e se il bersaglio è un non morto o un
  immondo. Spende uno slot libero di quel livello e restituisce i dadi radiosi da tirare: 2d8 + 1d8
  per livello oltre il 1°, al massimo 5d8, più 1d8 contro non morti e immondi.
- Arma sacra: effetto `SACRED_WEAPON`, somma il mod. CAR (minimo + 1) al tiro per colpire degli
  attacchi con arma (non al colpo senz'armi). Termina a richiesta, a 0 PF, alla morte e con il
  riposo lungo.
- Percezione del divino, Scacciare gli empi, Tocco purificante e Nimbo sacro consumano solo l'uso;
  la CD di Scacciare gli empi è quella degli incantesimi.
- Attacco extra: 2 attacchi per azione Attacco.
- Aura di protezione: mod. CAR (minimo + 1) sommato a tutti i TS del paladino, se è cosciente.
- Punizione divina migliorata: + 1d8 radiosi negli attacchi in mischia con arma (non nel colpo
  senz'armi).

#### Ranger

| Privilegio                                                                | Liv.     | Tipo        | Costo        | Risorsa              | Recupero |
| ------------------------------------------------------------------------- | -------- | ----------- | ------------ | -------------------- | -------- |
| favored-enemy-1-type, -2-types, -3-enemies                                | 1, 6, 14 | DESCRITTIVO | PASSIVE      | —                    | —        |
| natural-explorer-1-terrain-type, -2-, -3-terrain-types                    | 1, 6, 10 | DESCRITTIVO | PASSIVE      | —                    | —        |
| ranger-fighting-style-archery                                             | 2        | PASSIVO     | PASSIVE      | —                    | —        |
| ranger-fighting-style-defense                                             | 2        | DESCRITTIVO | PASSIVE      | —                    | —        |
| ranger-fighting-style-dueling                                             | 2        | PASSIVO     | PASSIVE      | —                    | —        |
| ranger-fighting-style-two-weapon-fighting                                 | 2        | PASSIVO     | PASSIVE      | —                    | —        |
| primeval-awareness                                                        | 3        | USO         | ACTION       | uno slot incantesimo | —        |
| hunters-prey-colossus-slayer, -giant-killer, -horde-breaker               | 3        | DESCRITTIVO | —            | —                    | —        |
| ranger-extra-attack                                                       | 5        | PASSIVO     | PASSIVE      | —                    | —        |
| defensive-tactics-escape-the-horde, -multiattack-defense, -steel-will     | 7        | DESCRITTIVO | PASSIVE      | —                    | —        |
| ranger-lands-stride                                                       | 8        | DESCRITTIVO | PASSIVE      | —                    | —        |
| hide-in-plain-sight                                                       | 10       | DESCRITTIVO | ACTION       | —                    | —        |
| multiattack-volley, -whirlwind-attack                                     | 11       | DESCRITTIVO | ACTION       | —                    | —        |
| vanish                                                                    | 14       | DESCRITTIVO | BONUS_ACTION | —                    | —        |
| superior-hunters-defense-evasion, -stand-against-the-tide, -uncanny-dodge | 15       | DESCRITTIVO | —            | —                    | —        |
| feral-senses                                                              | 18       | DESCRITTIVO | PASSIVE      | —                    | —        |
| foe-slayer                                                                | 20       | DESCRITTIVO | PASSIVE      | —                    | —        |

- Consapevolezza primordiale: dato richiesto il livello dello slot; spende uno slot libero di quel
  livello.
- Attacco extra: 2 attacchi per azione Attacco.
- Il dado extra di Ammazzacolossi lo aggiunge il client, una volta per turno.

#### Stregone

| Privilegio                             | Liv.      | Tipo               | Costo        | Risorsa                            | Recupero  |
| -------------------------------------- | --------- | ------------------ | ------------ | ---------------------------------- | --------- |
| draconic-resilience                    | 1         | DESCRITTIVO        | PASSIVE      | —                                  | —         |
| dragon-ancestor-* (10 opzioni)         | 1         | DESCRITTIVO        | PASSIVE      | —                                  | —         |
| font-of-magic                          | 2         | RISORSA            | PASSIVE      | SORCERY_POINTS: pari al livello    | LONG_REST |
| flexible-casting-creating-spell-slots  | 2         | USO                | BONUS_ACTION | SORCERY_POINTS                     | —         |
| flexible-casting-converting-spell-slot | 2         | USO                | BONUS_ACTION | uno slot incantesimo               | —         |
| metamagic-1, -2, -3 (8 opzioni)        | 3, 10, 17 | USO                | nel lancio   | SORCERY_POINTS                     | —         |
| elemental-affinity                     | 6         | PASSIVO ed EFFETTO | FREE         | 1 SORCERY_POINTS per la resistenza | —         |
| dragon-wings                           | 14        | DESCRITTIVO        | BONUS_ACTION | —                                  | —         |
| draconic-presence                      | 18        | USO                | ACTION       | 5 SORCERY_POINTS                   | —         |
| sorcerous-restoration                  | 20        | PASSIVO            | PASSIVE      | —                                  | —         |

**Magia flessibile**

- Creare uno slot: dato richiesto il livello, tra 1 e 5; costa 2, 3, 5, 6 o 7 punti stregoneria
  (dal 1° al 5° livello) e aggiunge 1 a `extraSpellSlots` di quel livello. `422` se i punti non
  bastano.
- Convertire uno slot: dato richiesto il livello dello slot; spende uno slot libero di quel livello
  e recupera tanti punti quanto il livello, senza superare il massimo (i punti in eccesso si
  perdono). `422` se non c'è uno slot libero.
- Gli slot creati spariscono con il riposo lungo (vedi "Riposi").

**Altri privilegi**

- Resilienza draconica: i PF in più li include l'utente in `maxHp`; la CA è descrittiva.
- Metamagia: si chiede con il lancio (`metamagic`, elenco delle opzioni usate). Costi: Careful,
  Distant, Empowered, Extended e Subtle 1 punto; Quickened 2; Heightened 3; Twinned pari al livello
  dell'incantesimo (1 per i trucchetti). `422` se l'opzione non è tra le scelte del personaggio, se i
  punti non bastano o se si usano due opzioni diverse da Empowered (una sola per incantesimo, più
  Empowered). Gli effetti (ritiri, gittata, tempo di lancio) li gestisce il frontend.
- Affinità elementale: il mod. CAR si somma alla prima voce di danno del tipo dell'antenato
  draconico (dalla scelta di `dragon-ancestor`). Spendendo 1 punto si attiva l'effetto
  `ELEMENTAL_AFFINITY`, resistenza a quel tipo; termina a richiesta e con il riposo lungo.
- Presenza draconica: consuma i punti e termina la concentrazione attuale; la sua concentrazione
  non è un incantesimo e non si salva.
- Ripristino stregonesco: il riposo breve restituisce 4 punti stregoneria.

#### Warlock

| Privilegio                                             | Liv.           | Tipo        | Costo              | Risorsa                                | Recupero   |
| ------------------------------------------------------ | -------------- | ----------- | ------------------ | -------------------------------------- | ---------- |
| dark-ones-blessing                                     | 1              | DESCRITTIVO | FREE               | —                                      | —          |
| eldritch-invocations (32 opzioni)                      | 2              | vedi sotto  | —                  | —                                      | —          |
| pact-of-the-blade, pact-of-the-chain, pact-of-the-tome | 3              | DESCRITTIVO | —                  | —                                      | —          |
| dark-ones-own-luck                                     | 6              | USO         | FREE               | DARK_ONES_OWN_LUCK: 1                  | SHORT_REST |
| fiendish-resilience                                    | 10             | EFFETTO     | nei riposi         | —                                      | —          |
| mystic-arcanum-6th-level … 9th-level                   | 11, 13, 15, 17 | USO         | come l'incantesimo | MYSTIC_ARCANUM_6 … MYSTIC_ARCANUM_9: 1 | LONG_REST  |
| hurl-through-hell                                      | 14             | USO         | FREE               | HURL_THROUGH_HELL: 1                   | LONG_REST  |
| eldritch-master                                        | 20             | USO         | 1 minuto           | ELDRITCH_MASTER: 1                     | LONG_REST  |

- Benedizione dell'oscuro: il frontend propone PF temporanei pari a mod. CAR + livello (minimo 1)
  con l'azione esistente.
- Fortuna dell'oscuro e Scagliare all'inferno consumano solo l'uso; i dadi sono nella descrizione.
- Resilienza immonda: il tipo di danno si sceglie nei riposi (`fiendishResilience`). Effetto
  `FIENDISH_RESILIENCE_<TIPO>`, resistenza a quel tipo; dura finché l'utente non ne sceglie un
  altro, anche dopo il riposo lungo (eccezione alla regola dei riposi).
- Arcano mistico: metodo di lancio `MYSTIC_ARCANUM`; consuma l'uso del livello dell'incantesimo, che
  è anche il livello di lancio. Gli incantesimi di 6°–9° livello del warlock si lanciano solo così
  (`422` con SLOT e PACT_SLOT).
- Maestro mistico: azzera gli slot del patto usati.
- Suppliche:
  - Agonizing Blast: mod. CAR ai danni di Eldritch Blast. Thirsting Blade: 2 attacchi per azione
    Attacco. Book of Ancient Secrets: rituali (vedi "Incantesimi del personaggio").
  - Suppliche che concedono un incantesimo, lanciato con il metodo `FEATURE` e la supplica nel
    campo `feature` (l'incantesimo non deve essere tra quelli del personaggio): a volontà, senza
    consumare nulla, Armor of Shadows, Ascendant Step, Beast Speech, Chains of Carceri, Eldritch
    Sight, Fiendish Vigor, Mask of Many Faces, Master of Myriad Forms, Misty Visions, Otherworldly
    Leap, Visions of Distant Realms e Whispers of the Grave; una volta per riposo lungo, con uno slot
    del patto e un uso (`<SUPPLICA>`: 1, LONG_REST), Bewitching Whispers, Dreadful Word, Minions of
    Chaos, Mire the Mind, Sculptor of Flesh, Sign of Ill Omen e Thief of Five Fates.
  - Le altre sono DESCRITTIVE; le competenze di Beguiling Influence le aggiunge l'utente.


#### Razze

| Tratto                                                  | Razza                                           | Liv.    | Tipo        | Costo              | Risorsa                                                                | Recupero   |
| ------------------------------------------------------- | ----------------------------------------------- | ------- | ----------- | ------------------ | ---------------------------------------------------------------------- | ---------- |
| darkvision                                              | nano, elfo, gnomo, mezzelfo, mezzorco, tiefling | 1       | DESCRITTIVO | PASSIVE            | —                                                                      | —          |
| dwarven-resilience                                      | nano                                            | 1       | PASSIVO     | PASSIVE            | —                                                                      | —          |
| dwarven-combat-training, tool-proficiency, stonecunning | nano                                            | 1       | DESCRITTIVO | PASSIVE            | —                                                                      | —          |
| dwarven-toughness                                       | nano delle colline                              | 1       | DESCRITTIVO | PASSIVE            | —                                                                      | —          |
| keen-senses, fey-ancestry, trance                       | elfo                                            | 1       | DESCRITTIVO | PASSIVE            | —                                                                      | —          |
| elf-weapon-training, extra-language                     | alto elfo                                       | 1       | DESCRITTIVO | PASSIVE            | —                                                                      | —          |
| high-elf-cantrip                                        | alto elfo                                       | 1       | USO         | come l'incantesimo | —                                                                      | —          |
| lucky, brave, halfling-nimbleness                       | halfling                                        | 1       | DESCRITTIVO | PASSIVE            | —                                                                      | —          |
| naturally-stealthy                                      | halfling piedelesto                             | 1       | DESCRITTIVO | PASSIVE            | —                                                                      | —          |
| draconic-ancestry                                       | dragonborn                                      | 1       | DESCRITTIVO | PASSIVE            | —                                                                      | —          |
| breath-weapon                                           | dragonborn                                      | 1       | USO         | ACTION             | BREATH_WEAPON: 1                                                       | SHORT_REST |
| damage-resistance                                       | dragonborn                                      | 1       | PASSIVO     | PASSIVE            | —                                                                      | —          |
| gnome-cunning                                           | gnomo                                           | 1       | DESCRITTIVO | PASSIVE            | —                                                                      | —          |
| artificers-lore, tinker                                 | gnomo delle rocce                               | 1       | DESCRITTIVO | PASSIVE            | —                                                                      | —          |
| fey-ancestry, skill-versatility                         | mezzelfo                                        | 1       | DESCRITTIVO | PASSIVE            | —                                                                      | —          |
| menacing                                                | mezzorco                                        | 1       | DESCRITTIVO | PASSIVE            | —                                                                      | —          |
| relentless-endurance                                    | mezzorco                                        | 1       | USO         | nei danni          | RELENTLESS_ENDURANCE: 1                                                | LONG_REST  |
| savage-attacks                                          | mezzorco                                        | 1       | PASSIVO     | PASSIVE            | —                                                                      | —          |
| hellish-resistance                                      | tiefling                                        | 1       | PASSIVO     | PASSIVE            | —                                                                      | —          |
| infernal-legacy                                         | tiefling                                        | 1, 3, 5 | USO         | come l'incantesimo | INFERNAL_LEGACY_HELLISH_REBUKE: 1 (3), INFERNAL_LEGACY_DARKNESS: 1 (5) | LONG_REST  |

L'umano non ha tratti da automatizzare.

- Resilienza nanica, Resistenza ai danni e Resistenza infernale: le resistenze della scheda
  (veleno, tipo della discendenza, fuoco). Il vantaggio ai TS contro il veleno è descrittivo.
- Soffio: la scheda mostra CD (8 + mod. COS + bonus di competenza), tipo di danno, area e TS dalla
  discendenza, e i danni: 2d6, 3d6 dal 6° livello, 4d6 dall'11°, 5d6 dal 16°. L'uso consuma la
  risorsa; gli effetti sui bersagli sono fuori scope.
- Tenacia implacabile: vedi "Danni e punti ferita"; l'uso è la risorsa `RELENTLESS_ENDURANCE`.
- Attacchi selvaggi: un dado dell'arma in più nei critici degli attacchi in mischia, sommato a
  Critico brutale.
- Retaggio infernale: Thaumaturgy a volontà; Hellish Rebuke dal 3° livello, lanciato al 2°
  livello; Darkness dal 5° livello. Caratteristica CAR; la concentrazione di Darkness segue le
  regole normali.
- Trucchetto dell'alto elfo: un trucchetto da mago scelto in `featureChoices`, fuori dai limiti di
  classe; caratteristica INT.
- Incantesimi dei privilegi: Retaggio infernale, trucchetto dell'alto elfo e suppliche si lanciano
  con il metodo `FEATURE` e il privilegio nel campo `feature`. Il privilegio decide caratteristica,
  livello di lancio e risorsa consumata; non serve una classe da incantatore (CD e bonus per
  colpire usano il bonus di competenza e quella caratteristica). `422` se il personaggio non ha il
  privilegio, se l'incantesimo non è tra quelli che concede o se l'uso è esaurito.
- Robustezza nanica: i PF in più li include l'utente in `maxHp`, come Resilienza draconica.
- Le competenze dei tratti (es. Sensi acuti, Minaccioso, Versatilità nelle abilità) le aggiunge
  l'utente. Fortunato, Coraggioso, Astuzia gnomesca, Retaggio fatato e Agilità halfling li suggerisce
  il frontend.

### Riposi

- **Riposo breve**: l'utente può spendere dadi vita; per ognuno recupera il risultato del dado più il
  modificatore di Costituzione, minimo 0 [D]. Si recuperano le risorse con recupero breve e gli slot
  del patto. Recupero arcano (mago) e Recupero naturale (druido della Terra) recuperano slot una volta
  per riposo lungo, fino al limite del privilegio.
- **Riposo lungo**: richiede almeno 1 PF. PF al massimo, PF temporanei a 0, recupero di dadi vita
  spesi pari alla metà dei dadi totali (minimo 1), tutti gli slot e tutte le risorse, slot extra
  azzerati, indebolimento ridotto di 1, tiri contro la morte azzerati, fine della concentrazione e
  degli effetti attivi (salvo Resilienza immonda del warlock).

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
  applicati; Forma selvatica traccia gli usi e l'effetto attivo, non le statistiche, i PF e la
  durata della bestia.
- Iniziativa condivisa del party, turni gestiti dal DM, aggiornamenti in tempo reale.
- Calcolo della CA dall'equipaggiamento (la CA resta inserita dall'utente), oggetti magici, catalogo
  dell'equipaggiamento oltre alle armi, talenti, background, ingombro.
- Aumento automatico dei PF massimi e dei punteggi di caratteristica salendo di livello.
- Traduzione dei testi SRD.
