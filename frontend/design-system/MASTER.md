# Design system di D&D Manager

Riferimento per tutte le schermate. I token sono in `@theme` di
[projects/ui/src/styles.css](../projects/ui/src/styles.css) e si vedono in Storybook
(_Design system/Token_). Una pagina con esigenze particolari può avere regole proprie in
`design-system/pages/<pagina>.md`, che prevalgono su questo file.

## Direzione

- **Uso**: schede consultate durante il gioco, spesso di sera e con molti numeri. Da qui la
  densità alta, il tema scuro e le cifre tabulari.
- **Stile**: _Data-Dense Dashboard_ (da ui-ux-pro-max): layout compatto, bordi sottili, badge di
  stato, niente effetti 3D, ombre pesanti o animazioni decorative.
- **Tema**: solo scuro (`color-scheme: dark`). I componenti usano solo token semantici, quindi un
  tema chiaro si può aggiungere ridefinendo i token, senza toccare i componenti.
- **Palette**: tonalità pastello attorno al teal `#0A7988`. Il database di ui-ux-pro-max non ha
  palette pastello su fondo scuro: i colori sono scelti a mano e verificati per WCAG AA.

## Colori

Classi Tailwind: `bg-<token>`, `text-<token>`, `border-<token>`. La palette predefinita di
Tailwind è disattivata: niente colori grezzi nei componenti.

| Token           | Valore                    | Uso                                   | Contrasto                |
| --------------- | ------------------------- | ------------------------------------- | ------------------------ |
| `canvas`        | `#151B20`                 | sfondo della pagina                   | testo `fg` 14,5:1        |
| `surface`       | `#1D262C`                 | card e pannelli                       | testo `fg` 12,8:1        |
| `surface-muted` | `#253139`                 | campi, hover, riquadri interni        | testo `fg` 11,1:1        |
| `fg`            | `#E4ECEE`                 | testo principale                      |                          |
| `fg-muted`      | `#A3B5BB`                 | testo secondario, aiuti               | 7,2:1 su `surface`       |
| `primary`       | `#0A7988`                 | azione principale                     | testo bianco 5,1:1       |
| `primary-hover` | `#086975`                 | hover dell'azione principale          | testo bianco 6,4:1       |
| `on-primary`    | `#FFFFFF`                 | testo su `primary`                    |                          |
| `primary-soft`  | `#8FD3D9`                 | link, valori in evidenza              | 9,1:1 su `surface`       |
| `accent`        | `#F2C394`                 | azioni di gioco (tiri), usi, risorse  | testo `on-accent` 9,5:1  |
| `accent-hover`  | `#E8B07A`                 | hover dell'accento                    | testo `on-accent` 8,0:1  |
| `on-accent`     | `#1D262C`                 | testo su `accent`                     |                          |
| `danger`        | `#B84A55`                 | azioni distruttive                    | testo bianco 5,1:1       |
| `danger-hover`  | `#A8434D`                 | hover delle azioni distruttive        | testo bianco 5,9:1       |
| `on-danger`     | `#FFFFFF`                 | testo su `danger`                     |                          |
| `danger-soft`   | `#F2A7AE`                 | testi e bordi di errore               | 8,0:1 su `surface`       |
| `success-soft`  | `#A8D5B5`                 | successo, PF alti                     | 9,4:1 su `surface`       |
| `warning-soft`  | `#EED49A`                 | avvisi, condizioni                    | 10,6:1 su `surface`      |
| `info-soft`     | `#A7C4EC`                 | informazioni                          | 8,6:1 su `surface`       |
| `magic-soft`    | `#C8B6EE`                 | magia: incantesimi, concentrazione    | 8,3:1 su `surface`       |
| `ring`          | `#8FD3D9`                 | contorno del focus                    | 10,3:1 su `canvas`       |
| `input-border`  | `#7A8E97`                 | bordo dei campi (non testo, min. 3:1) | 3,9:1 su `surface-muted` |
| `divider`       | `rgb(255 255 255 / 0.07)` | divisori decorativi                   | solo decorativo          |

I badge pastello usano il testo del colore di stato su un fondo dello stesso colore al 14%.

## Tipografia

- **Titoli ed etichette in maiuscolo**: Cinzel 600 (`font-heading`), applicato a `h1`–`h3`.
- **Testo**: Source Sans 3 variabile (`font-sans`), 16px con interlinea 1,5; mai sotto i 13px.
- **Numeri in colonna** (PF, CA, modificatori): `tabular-nums`.
- I font sono nel progetto (pacchetti fontsource): nessuna richiesta a servizi esterni.

## Layout responsive (mobile-first)

- Si progetta prima per il telefono (circa 375px): una colonna, azioni a tutta larghezza.
- Le varianti `sm:`, `md:`, `lg:` aggiungono i layout più larghi: es. elenchi in griglia
  `sm:grid-cols-2 lg:grid-cols-3`, azioni affiancate e allineate a destra da `sm:`.
- Contenuto in un contenitore `max-w-6xl` con `px-4`; niente scroll orizzontale.

## Forme e spaziature

- Angoli `rounded-lg` (8px); badge `rounded-full`.
- Scala di spaziatura di Tailwind (multipli di 4px); nei pannelli densi `gap-2`–`gap-4`.
- Bersagli cliccabili alti almeno 44px (`min-h-11`).

## Interazione e accessibilità

- Focus sempre visibile: `outline-2` `outline-ring` con `outline-offset-2` su `:focus-visible`.
- Transizioni di colore di 150ms; animazioni solo con `motion-safe:`.
- Etichette sempre visibili sopra i campi; aiuto ed errori sotto il campo, collegati con
  `aria-describedby`; `aria-invalid` sui campi con errori.
- Errori mostrati dopo che il campo è stato toccato (o all'invio del form).
- Il significato non sta solo nel colore: titoli degli alert, numeri accanto alle barre,
  `aria-label` sugli indicatori grafici.
- Niente emoji come icone: SVG con `aria-hidden="true"` se decorative.

## Icone

- Libreria [ng-icons](https://ng-icons.github.io/ng-icons): ogni icona è importata singolarmente,
  quindi nel bundle finiscono solo quelle usate.
- **Lucide** (prefisso `lucide…`) per le azioni dell'interfaccia: aggiungi, modifica, elimina,
  esci, chiudi.
- **Game-icons** (prefisso `game…`) per i concetti di gioco: classi, dadi, incantesimi, punti
  ferita. Licenza CC BY 3.0: l'attribuzione è nella pagina Crediti (`/credits`).
- Un'icona accanto al testo è decorativa (nessuna `label`); un pulsante con la sola icona ha
  `aria-label`. Dimensione predefinita `1.25em`, colore ereditato dal testo.

## Componenti di `@dnd/ui`

| Componente    | Selettore                         | Note                                                               |
| ------------- | --------------------------------- | ------------------------------------------------------------------ |
| `Button`      | `button[uiButton]`, `a[uiButton]` | `ngpButton`; varianti; `loading` ignora i clic; hover non al tocco |
| `TextField`   | `ui-text-field`                   | `ngpFormField` + `ngpInput`; controllo di Signal Forms             |
| `NumberField` | `ui-number-field`                 | `ngpNumberField`: spinbutton con − e +, valore entro `min`/`max`   |
| `Select`      | `ui-select`                       | `ngpSelect`: combobox + listbox; `''` = nessuna scelta             |
| `Checkbox`    | `ui-checkbox`                     | `ngpCheckbox` (`role="checkbox"`); riga alta 44px                  |
| `Fieldset`    | `ui-fieldset`                     | sezione di un modulo: `<fieldset>` con `<legend>` come titolo      |
| `Alert`       | `ui-alert`                        | error (`role="alert"`), warning, success, info (`role="status"`)   |
| `Card`        | `ui-card`                         | pannello su `surface`                                              |
| `Badge`       | `ui-badge`                        | neutral, primary, success, warning, danger, info, magic            |
| `Dialog`      | `ui-dialog`                       | `ngpDialog` in overlay; `[(open)]`, `(closed)`, `[dialogActions]`  |
| `Icon`        | `ui-icon`                         | `[svg]` di ng-icons; decorativa, o `role="img"` con `label`        |
