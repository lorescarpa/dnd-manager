# Frontend di D&D Manager

Workspace Angular 22 (standalone, zoneless, Signals) con due progetti:

| Progetto         | Percorso            | Contenuto                                                |
| ---------------- | ------------------- | -------------------------------------------------------- |
| `dnd-app`        | `projects/dnd-app/` | l'applicazione: pagine, store, chiamate all'API          |
| `ui` (`@dnd/ui`) | `projects/ui/`      | componenti di presentazione del design system, Storybook |

Le scelte sono descritte in [docs/decisions.md](../docs/decisions.md#frontend-2026-12-09).

## Prerequisiti

- Node.js 22.22+, 24.15+ o 26+, con npm
- JDK 21: openapi-generator è un programma Java (il jar viene scaricato al primo uso)

## Comandi

```bash
npm install
npm start                 # http://localhost:4200, con il backend attivo su localhost:8080
npm test                  # test con Vitest
npm run build             # build di produzione in dist/dnd-app
npm run storybook         # http://localhost:6006
npm run build-storybook   # Storybook statico in dist/storybook/ui
npm run generate:api      # rigenera solo il client API
```

## Client API

Il client è generato da [docs/api.yaml](../docs/api.yaml) in `projects/dnd-app/src/app/api/`
con `typescript-angular` (configurazione in `openapitools.json`). Non si salva in git: `start`,
`build` e `test` lo rigenerano prima di partire, quindi segue sempre il contratto.

Gli array con `uniqueItems` diventano `Array` e non `Set` (`typeMappings` in
`openapitools.json`): `JSON.stringify` trasformerebbe un `Set` in `{}` nel corpo delle richieste.

L'app chiama l'API sotto `/api`. In sviluppo `projects/dnd-app/proxy.conf.json` inoltra quelle
richieste a `http://localhost:8080` togliendo il prefisso.

## Struttura dell'app

```
projects/dnd-app/src/app/
├── api/        client generato (non in git)
├── core/       autenticazione (store, interceptor, guardie), errori HTTP, etichette italiane
│               e guardia delle modifiche non salvate
├── layout/     shell delle pagine autenticate
├── features/   pagine, una cartella per funzionalità (auth, characters…), caricate in modo lazy
└── testing/    helper condivisi dai test
```

## Libreria UI

- Solo componenti di presentazione: niente client API, store o regole di gioco.
- I componenti interattivi usano le primitive di [Angular Primitives](https://angularprimitives.com)
  (`ng-primitives`) per comportamento e accessibilità; lo stile è Tailwind. Nei test, select e
  dialoghi si aprono in un overlay in fondo al documento e in modo asincrono.
- Tailwind CSS 4 e i token del design system sono in `projects/ui/src/styles.css`, importato
  sia dall'app sia da Storybook. Colori, tipografia e regole sono descritti in
  [design-system/MASTER.md](design-system/MASTER.md).
- Ogni componente ha le sue story (`*.stories.ts`) accanto al codice; il pannello a11y di
  Storybook segnala i problemi di accessibilità.
- Icone: [ng-icons](https://ng-icons.github.io/ng-icons) con Lucide (interfaccia) e Game-icons
  (concetti di gioco, CC BY 3.0). Le attribuzioni sono nella pagina `/credits` dell'app.
