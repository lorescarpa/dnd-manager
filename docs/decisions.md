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
- **Lettura per DM e party**: finché l'entità Campagna non esiste, il controllo usa una query
  nativa sulla tabella `campaigns`; da sostituire con JPQL nel passo delle campagne.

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
