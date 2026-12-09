import { Component, inject } from '@angular/core';
import { AuthStore } from '../../core/auth/auth-store';

@Component({
  selector: 'dnd-home-page',
  template: `
    <h1 class="text-2xl">Benvenuto{{ store.user() ? ', ' + store.user()!.displayName : '' }}</h1>
    <p class="mt-2 text-fg-muted">Da qui gestirai le tue schede personaggio e le tue campagne.</p>
  `,
})
export class HomePage {
  protected readonly store = inject(AuthStore);
}
