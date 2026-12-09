import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/** Attribution of the third-party content: rules, icons and fonts. Public, outside the shell. */
@Component({
  selector: 'dnd-credits-page',
  imports: [RouterLink],
  host: { class: 'block px-4 py-10' },
  template: `
    <main class="mx-auto max-w-2xl">
      <a routerLink="/" class="text-primary-soft underline underline-offset-2 hover:text-fg"
        >Torna all'applicazione</a
      >
      <h1 class="mt-6 text-2xl">Crediti</h1>

      <section class="mt-6" aria-labelledby="credits-srd">
        <h2 id="credits-srd" class="text-lg">Regole</h2>
        <p class="mt-2">
          Quest'opera include materiale tratto dal System Reference Document 5.1 ("SRD 5.1") di
          Wizards of the Coast LLC, disponibile su
          <a
            class="text-primary-soft underline underline-offset-2"
            href="https://dnd.wizards.com/resources/systems-reference-document"
            >dnd.wizards.com</a
          >. L'SRD 5.1 è distribuito con licenza
          <a
            class="text-primary-soft underline underline-offset-2"
            href="https://creativecommons.org/licenses/by/4.0/legalcode"
            >Creative Commons Attribution 4.0 International</a
          >.
        </p>
      </section>

      <section class="mt-6" aria-labelledby="credits-icons">
        <h2 id="credits-icons" class="text-lg">Icone</h2>
        <ul class="mt-2 list-disc space-y-2 pl-5">
          <li>
            Icone di gioco da
            <a class="text-primary-soft underline underline-offset-2" href="https://game-icons.net"
              >game-icons.net</a
            >
            (Lorc, Delapouite e altri autori), con licenza
            <a
              class="text-primary-soft underline underline-offset-2"
              href="https://creativecommons.org/licenses/by/3.0/"
              >CC BY 3.0</a
            >.
          </li>
          <li>
            Icone dell'interfaccia da
            <a class="text-primary-soft underline underline-offset-2" href="https://lucide.dev"
              >Lucide</a
            >, con licenza ISC.
          </li>
        </ul>
      </section>

      <section class="mt-6" aria-labelledby="credits-fonts">
        <h2 id="credits-fonts" class="text-lg">Caratteri</h2>
        <p class="mt-2">
          Cinzel e Source Sans 3, con licenza
          <a
            class="text-primary-soft underline underline-offset-2"
            href="https://openfontlicense.org"
            >SIL Open Font License 1.1</a
          >.
        </p>
      </section>
    </main>
  `,
})
export class CreditsPage {}
