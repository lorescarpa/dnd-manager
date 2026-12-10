# Decisioni di progetto

Scelte prese durante la stesura di `api.yaml` dove `domain.md` non era esplicito.

## API v1 (2026-11-11)

- **Campagne per personaggio**: al massimo una (risolto il segnaposto in `domain.md`).
- **campaignId**: non inviabile dal client; cambia solo con `POST /campaigns/join` e
  `DELETE /campaigns/{id}/characters/{characterId}`.
- **speed in piedi** (int 0–120), come nell'SRD. Default dalla razza: 25 ft per nano,
  gnomo e halfling; 30 ft per le altre.
- **Default in creazione**: `level` 1, `currentHp` = `maxHp`, `temporaryHp` 0,
  competenze e inventario vuoti.
- **Login**: restituisce solo `{ accessToken, tokenType: "Bearer" }`, senza `expiresIn`.
- **Registrazione**: `201` con il profilo utente, senza token.
- **Password**: 8–32 caratteri. Il backend rifiuta comunque (400) le password oltre i 72 byte UTF-8, il limite di BCrypt.
- **Inventario**: incorporato nella scheda; ogni PUT sostituisce l'intera lista. Gli `id`
  degli oggetti sono solo in risposta.
- **PUT personaggio**: sostituzione completa, con `version` obbligatorio (`409` se non coincide).
- **PUT campagna**: senza `version`, vale l'ultima scrittura.
- **Liste**: `CharacterSummary` e `CampaignSummary` invece degli oggetti completi.
- **Campagna in risposta**: `dm { id, displayName }` e `participants`
  `[{ userId, displayName, characterId, characterName }]`; `inviteCode` solo per il DM.
- **Codici enum**: inglese in maiuscolo con underscore; razze base SRD senza sottorazze.
- **Errori**: Problem Details. `404` se l'utente non può leggere la risorsa, `403` se può
  leggerla ma non eseguire l'azione. Join: `404` codice inesistente, `409` personaggio già
  assegnato o utente già presente, `422` personaggio non proprio o utente DM.
- **Token JWT**: validità 3 ore, configurabile con `app.jwt.expiration`.
- **Lingua dei messaggi API**: sempre inglese, indipendentemente da `Accept-Language`. Le
  traduzioni in italiano sono gestite dall'interfaccia Angular.

## Personaggio (2026-11-20)

- **Tipi di dominio separati dai DTO generati**: calcoli ed entità usano enum e record del
  package `character` (`AbilityScores`, `AbilityKey`, `SkillKey`, ...), non quelli generati da
  `api.yaml`; la conversione avviene nel mapper. `SkillKey` contiene la caratteristica associata.
- **Ordine dell'inventario**: in risposta gli oggetti sono ordinati per `name`. Non si salva una
  posizione, quindi l'ordine inviato nella PUT non viene conservato.
- **Lettura per DM e party**: inizialmente una query nativa sulla tabella `campaigns`, perché
  l'entità Campagna non esisteva; riscritta in JPQL con le campagne (2026-12-06).

## Personaggio: service e API (2026-12-01)

- **Conflitti nella PUT**: due controlli, entrambi `409`. Il service confronta la `version` inviata
  con quella attuale (modifiche già salvate); `@Version` rileva quelle salvate da un'altra
  transazione durante l'aggiornamento.
- **Conflitti nella DELETE**: `409` se un'altra richiesta modifica o elimina il personaggio durante
  l'eliminazione. Il client non invia `version`: la DELETE non controlla quale versione ha letto.
- **Campi obbligatori della PUT**: un campo omesso dà `400`, mai un valore vuoto (omettere
  `inventory` lo cancellerebbe). In `api.yaml` `version` sta in un sotto-schema di `allOf`: se
  `properties` è accanto ad `allOf`, il generatore (7.27.0) ignora i `required` ereditati.
- **`null` nelle liste** (es. `"inventory": [null]`): `400`, rifiutato da Jackson per tutte le
  richieste, perché la validazione generata non lo controlla. In creazione, `null` al posto di
  un'intera lista facoltativa equivale invece a una lista vuota.
- **Ordinamento in risposta**: inventario per `name` senza distinguere maiuscole e minuscole (a
  parità di nome, per `id`), competenze nell'ordine degli enum. Lo applica il mapper, così POST,
  PUT e GET restituiscono lo stesso ordine.
- **Creazione con il token di un utente eliminato**: `401`, come per `/users/me`.

## Campagne (2026-12-06)

- **Codice d'invito**: generato con `SecureRandom`, 8 caratteri tra maiuscole e cifre. Al join il
  codice inviato viene convertito in maiuscolo, quindi maiuscole e minuscole sono equivalenti. Se
  il codice generato esiste già se ne genera un altro (al massimo 10 tentativi).
- **Join e rimozione non cambiano la `version` del personaggio**: `campaignId` non fa parte dei
  campi sostituiti dalla PUT, quindi un giocatore che sta modificando la scheda non riceve un `409`
  perché il DM l'ha rimosso. `updatedAt` invece cambia.
- **Join simultanei**: l'`UPDATE` collega il personaggio solo se è ancora senza campagna, in modo
  atomico; se un'altra richiesta l'ha già collegato, `409`. Due personaggi dello stesso utente
  nella stessa campagna sono bloccati dal vincolo unico del database, anche qui con `409`.
- **Ordine dei controlli nel join**: `404` codice inesistente, poi `422` (personaggio non
  dell'utente o inesistente, utente DM), poi `409`. Un personaggio inesistente e uno di un altro
  utente danno la stessa risposta, così non si scopre quali id esistono.
- **Rimozione di un personaggio**: `404` se l'utente non può leggere la campagna o se il
  personaggio non è collegato a quella campagna; `403` se un partecipante prova a rimuovere il
  personaggio di un altro.
- **`inviteCode` per i non DM**: omesso dal JSON, non `null`. Lo fa una configurazione di Jackson
  (mix-in) limitata a quel campo, perché altri campi `null` (`description`, `campaignId`) sono
  obbligatori nel contratto e vanno scritti.
- **Ordinamento**: campagne per `title`, partecipanti per `displayName`, a parità per `id`.
- **Limite noto**: il controllo "codice libero" e l'inserimento non sono atomici. Se due creazioni
  simultanee estraessero lo stesso codice, la seconda fallirebbe con `500`; con 36⁸ codici la
  probabilità è trascurabile.

## Combattimento: ambito e dati (2026-12-06)

- **Ambito**: versione completa entro i limiti dell'SRD 5.1. Privilegi di classe, delle 12
  sottoclassi SRD e di razza, incantesimi e slot, maestria e sottorazze. La multiclasse resta
  esclusa: cambierebbe il modello di base (livello, dadi vita e slot per classe).
- **Sottoclassi**: l'SRD 5.1 contiene una sola sottoclasse per classe e le altre non hanno una
  licenza aperta. `subclass` diventa un enum con le 12 sottoclassi SRD più `CUSTOM`, che ha solo un
  nome libero. Tutto ciò che non è nell'SRD si inserisce come privilegio personalizzato, senza
  effetti automatici.
- **Migrazione dei personaggi esistenti**: un `subclass` di testo libero diventa `CUSTOM` con lo
  stesso testo come nome. La sottorazza viene impostata in automatico, perché ogni razza ha una
  sola sottorazza SRD. Per i dragonidi esistenti la discendenza draconica resta vuota nel database
  finché l'utente non la indica: la PUT la richiede.
- **Fonte dei dati SRD**: dataset `5e-database` (`5e-bits/5e-srd-api`, cartella
  `packages/5e-database/src/2014/en`) a un commit fissato. Il repository originale
  `5e-bits/5e-database` è stato archiviato il 2026-10-02. Uno script converte i JSON in una
  migrazione Flyway, quindi nessuna libreria nuova entra nell'applicazione. Il dataset non indica da
  quale documento sia stato trascritto: i dati vengono controllati a campione durante
  l'importazione.
- **Licenze**: il contenuto SRD 5.1 si usa con licenza CC-BY-4.0 di Wizards of the Coast, con la
  dichiarazione di attribuzione ufficiale nell'app e nel README. Il dataset è sotto licenza MIT e va
  riportata la sua nota di copyright. I dati SRD importati sono esclusi dalla licenza CC0 del
  repository.
- **Lingua dei dati SRD**: nomi e descrizioni restano in inglese, come nel dataset.
- **Stato salvato e stato del turno**: si salva tutto ciò che dura oltre il turno o che si ripristina
  con un riposo (PF, PF temporanei, dadi vita, slot, risorse, indebolimento, tiri contro la morte,
  condizioni, concentrazione, effetti attivi). Azioni usate, movimento, bonus temporanei alla CA,
  vantaggi, tiri e registro restano solo nel frontend e si perdono ricaricando la pagina.
- **Tiri di dado**: li fa il frontend, oppure l'utente inserisce il risultato dei dadi fisici. Il
  backend riceve i risultati solo quando cambiano lo stato salvato e controlla che siano nei limiti
  del dado.
- **Danni**: tiri salvezza, Eludere e Schivata prodigiosa li applica il frontend alla quantità
  inviata, perché il backend non conosce la fonte del danno (non ci sono mostri né bersagli). Il
  backend applica immunità, resistenze, vulnerabilità, PF temporanei e le regole sui 0 PF.
- **Dadi vita nel riposo breve**: ogni dado speso dà almeno 0 PF, anche con modificatore di
  Costituzione negativo. L'SRD non lo dice esplicitamente.
- **Azioni di combattimento e `version`**: le azioni di combattimento e di riposo non richiedono
  `version`. Il backend blocca la riga del personaggio per tutta l'operazione
  (`SELECT … FOR UPDATE`), così due azioni simultanee vengono applicate una dopo l'altra senza
  perdere aggiornamenti. Incrementano la `version`, perché cambiano campi che anche la PUT
  sostituisce (`currentHp`, `temporaryHp`): una PUT basata su una lettura precedente riceve `409`.
- **Cambi di livello, classe o caratteristiche**: se la PUT rende non validi dati salvati
  (sottoclasse, maestria, scelte dei privilegi, incantesimi) viene rifiutata con `400`, così
  l'utente corregge i dati invece di perderli. Slot e risorse usati oltre il nuovo massimo vengono
  invece riportati al massimo, perché sono contatori e non scelte.
- **Categoria dell'armatura e scudo**: nuovi campi usati solo dalle condizioni dei privilegi (es.
  Movimento veloce, Movimento senza armatura, Arti marziali, Ira). La CA resta inserita
  dall'utente, quindi i privilegi che la cambiano (Difesa senza armatura, stile Defense) sono solo
  descrittivi (vedi "Privilegi automatizzati").
- **Limiti di quantità**: al massimo 20 attacchi e 50 privilegi personalizzati per personaggio.
- **Fasi**: documentazione; nucleo del combattimento (stato salvato, attacchi, danni, cure, tiri
  contro la morte, riposi); dati SRD, incantesimi e slot; privilegi automatizzati, preceduti
  dall'elenco dettagliato in `domain.md`; frontend.

## Dati SRD (2026-12-06)

- **Commit del dataset**: `7a36b5c14508eec72b9acfc804a485fed403cff6` di `5e-bits/5e-srd-api`
  (12/11/2026), cartella `packages/5e-database/src/2014/en`.
- **Script di importazione**: Python con la sola libreria standard, in `tools/srd-import/`. Scarica
  i JSON al commit fissato e genera la migrazione Flyway; i JSON non entrano nel repository. L'output
  è ordinato, quindi rilanciare lo script produce lo stesso file. Un aggiornamento del dataset è una
  nuova migrazione generata da un nuovo commit.
- **Armi senza dadi di danno**: cerbottana (danno fisso 1) e rete (nessun danno) non entrano nel
  catalogo, perché un attacco richiede almeno un dado. Si possono annotare nell'inventario.
- **Proprietà `monk` del dataset**: non è una proprietà delle armi SRD ma indica le armi da monaco.
  Resta fuori da `srd_weapon_properties` (V4) ed entra come colonna `monk` di `srd_weapons` con i
  dati dei privilegi (V8), per Arti marziali.
- **Incantesimi con più tipi di danno** (Flame Strike, Ice Storm, Meteor Swarm): `SpellEffect.damage`
  è un elenco, una voce per tipo di danno.
- **Incantesimi del dominio della Vita**: il dataset non contiene Guardian of Faith tra quelli di 7°
  livello. Lo script lo aggiunge come correzione e si ferma se una versione futura del dataset lo
  contiene già. La correzione è stata applicata rigenerando `V4__srd_data.sql`, che non era ancora
  stata rilasciata: i database locali che l'avevano già applicata vanno ricreati.
- **Libro degli incantesimi del mago**: nessun limite al numero di incantesimi salvati, perché il
  mago può copiare quelli trovati durante il gioco; si controlla solo il limite dei preparati.
- **Arcano mistico e recupero di slot nel riposo breve** (Recupero arcano, Recupero naturale): sono
  utilizzabili una volta per riposo lungo e richiedono le risorse usate, che arrivano con la fase dei
  privilegi. Fino ad allora vengono rifiutati. (Applicata con i privilegi automatizzati, 2026-12-09.)
- **Rituali per classe**: `domain.md` dice che si possono lanciare senza slot "se la classe lo
  consente". Si applicano le regole SRD di ogni classe: il mago lancia come rituale gli incantesimi
  del suo libro, anche se non preparati; chierico e druido solo quelli preparati; il bardo quelli
  che conosce; il warlock solo con la supplica Book of Ancient Secrets, sugli incantesimi che
  conosce. Paladino, ranger e stregone non possono lanciare rituali.
- **Slot salvati come array**: `spellSlotsUsed` ed `extraSpellSlots` sono colonne `integer[]` di
  9 elementi, uno per livello, invece di 18 colonne o di una tabella figlia. Hibernate mappa da solo
  un `int[]` Java su un array PostgreSQL; i CHECK del database controllano lunghezza, assenza di
  NULL e valori ≥ 0. Il limite "usati ≤ massimo" resta nel backend, perché il massimo viene dalla
  tabella di classe.

## Privilegi automatizzati (2026-12-08)

- **Formato dell'elenco** in `domain.md`: una tabella per classe (privilegio, livello, tipo, costo,
  risorsa, recupero), con sotto le regole dei privilegi che si usano o si attivano. I tipi sono
  PASSIVO, RISORSA, USO, EFFETTO e DESCRITTIVO.
- **Valori per livello** (usi di Ira, bonus ai danni dell'Ira, punti stregoneria, punti ki, dadi di
  Attacco furtivo…): vengono dal campo `class_specific` delle tabelle di classe del dataset, importato
  con una nuova migrazione generata dallo script, come il resto dei dati SRD. Le regole che il
  dataset riporta solo nel testo delle descrizioni (formule come 5 × livello di Imposizione delle
  mani, valori fissi come i 2 usi di Forma selvatica, i dadi di Colpo divino, i costi della
  metamagia) sono costanti con nome nella classe di dominio pura, con il riferimento al privilegio
  SRD e i loro test unitari: importarle vorrebbe dire interpretare il testo.
- **Ira con armatura pesante**: come nell'SRD, si attiva e consuma l'uso, ma non dà benefici.
- **Punti stregoneria oltre il massimo**: convertire uno slot è sempre ammesso; i punti in eccesso
  si perdono, senza errore.
- **CA nei privilegi**: Difesa senza armatura (barbaro, monaco) e lo stile Defense restano
  descrittivi, perché la CA la inserisce l'utente; una CA calcolata cambierebbe lo scope.
- **Correzione manuale delle risorse**: l'utente può impostare gli usi spesi di ogni risorsa, come
  per i privilegi personalizzati, per correggere errori e per i casi non automatizzati.
- **Effetti di un solo turno**: vantaggi, svantaggi, azioni in più e dadi extra una volta per turno
  (es. Attacco irruento, Attacco furtivo) non si salvano; li suggerisce o li aggiunge il frontend.
- **Stile Dueling**: si applica agli attacchi in mischia senza la proprietà TWO_HANDED; che l'altra
  mano sia libera lo controlla l'utente.
- **Ira implacabile**: il risultato del TS arriva con la richiesta di danni, come Tenacia
  implacabile; la CD è mostrata nella scheda. **Frenesia**: l'indebolimento + 1 si applica quando
  l'Ira finisce, anche con il riposo lungo (prima della riduzione del riposo).
- **Dati di classe da importare**: oltre a `class_specific`, la proprietà `monk` delle armi, finora
  ignorata, che serve ad Arti marziali.
- **Formato dei dati dei privilegi**: schema scritto a mano in V7 e dati generati in V8, come V3 e
  V4. I valori per livello sono in una tabella "lunga" (`srd_class_level_values`: classe,
  sottoclasse, chiave, livello, valore), una riga per ogni livello in cui il valore cambia, perché
  ogni classe ha chiavi diverse. Il 9999 con cui il dataset indica "senza limite" diventa NULL. I
  gradi di sfida di Distruggere non morti e Forma selvatica (frazioni) e i movimenti della Forma
  selvatica restano fuori, perché i privilegi sono descrittivi. Le varianti della discendenza
  draconica non sono tratti: i loro dati sono in `srd_draconic_ancestries`.
- **Incantesimi oltre i limiti**: il trucchetto in più del Circolo della Terra, i 3 trucchetti del
  Patto del tomo, i rituali di Book of Ancient Secrets e gli incantesimi di Arcano mistico si
  aggiungono ai limiti di classe; la regola "Incantesimi del personaggio" li elenca.
- **Incantesimi concessi dai privilegi**: un solo nuovo metodo di lancio, `FEATURE`, con il
  privilegio nel campo `feature`, per suppliche, Retaggio infernale e trucchetto dell'alto elfo. Il
  privilegio decide caratteristica, livello di lancio e risorsa consumata, anche senza classe da
  incantatore. L'incantesimo non deve essere tra quelli del personaggio; le suppliche a volontà non
  consumano nulla, le altre uno slot del patto e un uso per riposo lungo.
- **Maestria negli incantesimi e Incantesimo distintivo**: descrittivi, perché richiedono scelte di
  incantesimi che il catalogo non registra; l'utente corregge a mano slot e risorse.
- **Nuovi dati nelle richieste**: `songOfRestRoll` e `fiendishResilience` nei riposi, `metamagic` e
  `overchannel` nel lancio. Il risultato del Canto di riposo arriva già tirato perché il bardo può
  essere un altro personaggio.
- **Forma selvatica**: solo un effetto marcatore (`WILD_SHAPE`), senza statistiche né PF della
  bestia; i danni in eccesso si inviano con le normali azioni di danno.
- **Resilienza immonda**: l'effetto resta dopo il riposo lungo finché l'utente non sceglie un altro
  tipo; è l'unica eccezione alla fine degli effetti attivi nel riposo lungo.
- **Trucchetto dell'alto elfo**: scelto in `featureChoices`, non in `spells`, così resta fuori dai
  limiti di classe.
- **Tenacia implacabile**: l'uso si salva come risorsa `RELENTLESS_ENDURANCE` (1, LONG_REST),
  mostrata in `resources` come le altre; `relentlessEnduranceUsed` resta nella risposta ai danni. Il
  contratto non cambia, perché le chiavi di `CatalogKey` sono aperte. (Prima si era deciso di
  tenere solo il flag, ma la scheda non salvava se il privilegio era già stato usato.)
- **Tratti di razza da importare**: tratti per razza e sottorazza e le opzioni del trucchetto
  dell'alto elfo, nella stessa migrazione di `class_specific`.
- **Tabella delle razze**: unica, con la colonna Razza in più; Liv. è il livello del personaggio.
- **API dei privilegi**: un solo endpoint, `POST /characters/{id}/feature-uses`, con campi
  facoltativi validati per privilegio (`400` se mancano o non sono previsti), invece di un
  endpoint per privilegio: una trentina di privilegi usano in tutto 6 campi. Gli effetti
  terminano con `DELETE /characters/{id}/active-effects/{effect}`, idempotente come la fine della
  concentrazione e ammesso anche per Resilienza immonda; la correzione manuale delle risorse usa
  `PUT /characters/{id}/resources/{resource}/uses-spent`. Rientrano nella riga "Azioni di
  combattimento e riposi" dei permessi.
- **Valori dei privilegi nella scheda**: i dadi e le CD da mostrare (Attacco furtivo, dado
  d'ispirazione, CD del ki, CD di Ira implacabile, Soffio…) stanno nella voce del privilegio
  (`features[].dice`, `features[].saveDc`), non in campi dedicati della scheda.
- **Contatori**: `Resource.max` è null per le risorse senza massimo che contano gli usi (Ira
  implacabile, Sovraccarico).
- **Stato salvato dei privilegi** (V9): si salvano solo gli usi spesi delle risorse e gli effetti
  attivi, con chiavi testuali nel formato di `CatalogKey` (alcune dipendono dalle scelte: suppliche,
  tipo di Resilienza immonda). Nessuna riga vuol dire 0 usi spesi. Quali risorse ha il personaggio,
  con massimo e recupero, lo calcola il backend da classe, sottoclasse, livello, razza, modificatori
  e scelte. Quando la scheda cambia, gli usi spesi scendono al nuovo massimo e quelli delle risorse
  che il personaggio non ha più si cancellano, come per gli slot.
- **Percezione del divino con massimo 0**: con mod. CAR ≤ −1 il massimo è 0 e la risorsa resta
  nella scheda, così l'utente vede che non ha usi.
- **Effetti passivi** (2026-12-09): chi ha un privilegio lo decide l'elenco `features` (livello,
  sottoclasse e scelte come stili, suppliche e antenato draconico), così le regole passive non
  ripetono quei controlli. Le stesse difese valgono nella scheda e nei danni applicati; un tipo con
  immunità non compare anche tra le resistenze.
- **Colpo senz'armi e "attacchi con arma"**: il colpo senz'armi non conta come attacco con arma per
  Attacco furtivo, Colpo divino, Arma sacra e Punizione divina migliorata. Critico brutale e
  Attacchi selvaggi gli si applicano solo quando ha il dado delle arti marziali.
- **Danni in più a ogni colpo**: un campo dedicato, `AttackOption.extraDamage` (es. Punizione
  divina migliorata), separato da `oncePerTurnDamage`, così il client sa cosa sommare a ogni colpo
  e cosa una sola volta per turno.
- **Competenze nei TS dai privilegi** (Mente sfuggente, Anima adamantina): calcolate dal backend,
  non salvate in `savingThrowProficiencies`, come gli altri valori che dipendono dal livello.
- **Danni e riposi con i privilegi** (2026-12-09): `relentlessRageSave` e `useRelentlessEndurance`
  esprimono una scelta fatta prima di conoscere l'esito delle difese, quindi non danno errore se non
  servono; i flag della risposta dicono se sono stati usati. Ira implacabile viene prima perché non
  consuma usi limitati. La fine degli effetti a 0 PF e alla morte si controlla al salvataggio, come
  la concentrazione, così vale per ogni azione. La fine della sola Frenesia è una correzione manuale,
  senza indebolimento. Se il + 1 di Frenesia nel riposo lungo uccide il personaggio, la risposta è
  `200` con il personaggio morto, perché è l'esito delle regole e non un errore della richiesta.
  `songOfRestRoll` senza dadi vita spesi è un `400`, perché lo si vede dalla sola richiesta.
- **Incantesimi dei privilegi** (2026-12-09): gli incantesimi salvati non indicano da dove vengono,
  quindi un rituale fuori dalla lista del warlock è un rituale di Book of Ancient Secrets; uno della
  lista resta un incantesimo conosciuto, perché l'utente non deve scegliere a quale limite contarlo.
  Per gli incantesimi di 6°–9° del warlock SLOT e PACT_SLOT danno un `422` che indica
  MYSTIC_ARCANUM, invece del messaggio generico sugli slot mancanti. La corrispondenza tra
  suppliche e incantesimi è una costante del dominio, perché i dati SRD la riportano solo nel testo.
- **Metamagia e Sovraccarico**: una sola opzione di metamagia per incantesimo, più Empowered, come
  nell'SRD. Il "livello dell'incantesimo" del costo di Twinned e dei danni di Sovraccarico è il
  livello di lancio (lo slot usato), come nell'uso comune della regola SRD.

## Frontend (2026-12-09)

- **Workspace Angular** con due progetti: l'app `dnd-app` e la libreria `ui` (`@dnd/ui`).
  L'app importa la libreria dal codice sorgente (alias in `tsconfig.json`), senza build
  intermedia né pubblicazione su npm.
- **Libreria `ui`**: solo componenti di presentazione del design system (dati con `input()`,
  eventi con `output()` o `model()`), senza client API, store o regole di gioco. Ogni componente
  ha le sue story in Storybook, con il controllo di accessibilità (addon a11y). I componenti si
  aggiungono quando una schermata li usa, non in anticipo.
- **Stile**: Tailwind CSS 4, con i token del design system in un CSS della libreria condiviso da
  app e Storybook.
- **Primitive (2026-12-10)**: i componenti interattivi di `@dnd/ui` (pulsante, campi, checkbox,
  select, dialogo) sono costruiti su [Angular Primitives](https://angularprimitives.com)
  (`ng-primitives`), direttive senza stile che danno comportamento e accessibilità (ruoli ARIA,
  tastiera, focus trap, overlay posizionati con floating-ui); l'aspetto resta in Tailwind. I
  componenti di `@dnd/ui` restano il contratto verso l'app e implementano Signal Forms; le
  primitive leggono lo stato del campo tramite l'`NgControl` che `[formField]` fornisce. La
  libreria è prima della 1.0: versione fissata con `~`. Il campo numerico riporta i valori dentro
  `min` e `max` invece di segnalarli come errore.
- **Design system**: solo tema scuro, palette pastello attorno al teal `#0A7988`, titoli in
  Cinzel e testo in Source Sans 3. I font sono nel progetto (fontsource), senza richieste a
  servizi esterni. Riferimento: `frontend/design-system/MASTER.md`.
- **Client API**: generato da `api.yaml` con openapi-generator (`typescript-angular`, stessa
  versione del backend) prima di build, test e avvio. Non si salva in git. Per le GET genera
  anche gli `httpResource` basati sui signal.
  Gli array con `uniqueItems` diventano `Array` e non `Set` (`typeMappings` in
  `openapitools.json`): `JSON.stringify` trasformerebbe un `Set` in `{}` nel corpo delle
  richieste.
- **Percorso `/api`**: il frontend chiama l'API sotto `/api`, così i percorsi dell'API
  (`/characters`, `/campaigns`…) non si confondono con le rotte dell'app. In sviluppo il proxy
  di `ng serve` toglie il prefisso e inoltra al backend, che resta invariato.
- **Stato**: SignalStore (`@ngrx/signals`) per lo stato condiviso, signal per quello locale.
- **Token JWT**: in `sessionStorage`. Resta dopo un ricaricamento e sparisce alla chiusura della
  scheda; vale comunque 3 ore. L'interceptor lo aggiunge solo alle richieste sotto `/api`; un
  `401` su una richiesta con il token chiude la sessione e riporta al login.
- **Registrazione**: la risposta non contiene il token, quindi il frontend accede subito con le
  stesse credenziali. Dopo il login si torna alla pagina richiesta (`returnUrl`), solo se è un
  percorso dell'app.
- **Errori dell'API**: i messaggi (in inglese) non si mostrano all'utente; il frontend li
  traduce in base allo stato (es. `401` al login, `409` email già registrata) e ai campi indicati
  in `errors[].field`.
- **Modifiche non salvate**: una guardia `canDeactivate` chiede conferma prima di lasciare un
  modulo modificato, con il dialogo nativo `confirm()` (accessibile ovunque, nessun componente in
  più); alla chiusura o al ricaricamento della scheda avvisa l'evento `beforeunload`.
