import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

/** Centered frame of the login and registration pages. */
@Component({
  selector: 'dnd-auth-card',
  imports: [RouterLink],
  host: { class: 'flex min-h-dvh items-center justify-center px-4 py-10' },
  template: `
    <main class="w-full max-w-sm">
      <p class="mb-6 text-center font-heading text-xl tracking-wide text-primary-soft">
        D&amp;D Manager
      </p>
      <div class="rounded-lg border border-divider bg-surface p-6">
        <h1 class="mb-5 text-2xl">{{ heading() }}</h1>
        <ng-content />
      </div>
      <ng-content select="[authFooter]" />
      <p class="mt-8 text-center text-sm text-fg-muted">
        <a routerLink="/credits" class="underline underline-offset-2 hover:text-fg">Crediti</a>
      </p>
    </main>
  `,
})
export class AuthCard {
  readonly heading = input.required<string>();
}
