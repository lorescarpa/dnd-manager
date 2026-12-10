import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { Button, Icon } from '@dnd/ui';
import { gameDiceTwentyFacesTwenty } from '@ng-icons/game-icons';
import { lucideLogOut } from '@ng-icons/lucide';
import { AuthStore } from '../core/auth/auth-store';

/** Frame of the authenticated pages: header with the user and the logout, then the page. */
@Component({
  selector: 'dnd-shell',
  imports: [RouterOutlet, RouterLink, Button, Icon],
  host: { class: 'flex min-h-dvh flex-col' },
  template: `
    <a
      href="#main"
      class="sr-only rounded-lg bg-primary px-4 py-2 text-on-primary focus:not-sr-only focus:absolute focus:top-2 focus:left-2"
    >
      Vai al contenuto
    </a>
    <header class="border-b border-divider bg-surface">
      <div class="mx-auto flex max-w-6xl items-center justify-between gap-4 px-4 py-2">
        <a
          routerLink="/"
          class="inline-flex items-center gap-2 font-heading text-lg tracking-wide text-primary-soft"
        >
          <ui-icon [svg]="brandIcon" size="1.5em" />
          D&amp;D Manager
        </a>
        <div class="flex items-center gap-3">
          @if (store.user(); as user) {
            <span class="text-fg-muted">{{ user.displayName }}</span>
          }
          <button uiButton variant="ghost" type="button" (click)="logout()">
            <ui-icon [svg]="logoutIcon" />
            Esci
          </button>
        </div>
      </div>
    </header>
    <main
      id="main"
      tabindex="-1"
      class="mx-auto w-full max-w-6xl flex-1 px-4 py-6 focus:outline-none"
    >
      <router-outlet />
    </main>
    <footer class="border-t border-divider px-4 py-3 text-center text-sm text-fg-muted">
      <a routerLink="/credits" class="underline underline-offset-2 hover:text-fg">Crediti</a>
    </footer>
  `,
})
export class Shell {
  protected readonly brandIcon = gameDiceTwentyFacesTwenty;
  protected readonly logoutIcon = lucideLogOut;
  protected readonly store = inject(AuthStore);
  private readonly router = inject(Router);

  constructor() {
    if (this.store.user() === null) {
      // A 401 is handled by the interceptor; other errors leave the header without the name.
      this.store.loadUser().catch(() => undefined);
    }
  }

  protected logout(): void {
    this.store.logout();
    void this.router.navigate(['/login']);
  }
}
