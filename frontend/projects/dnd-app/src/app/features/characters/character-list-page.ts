import { Component, ElementRef, computed, inject, signal, viewChild } from '@angular/core';
import { Alert, Badge, Button, Card, Dialog, Icon } from '@dnd/ui';
import { lucidePencil, lucidePlus, lucideTrash2 } from '@ng-icons/lucide';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { CharacterSummary, CharactersService } from '../../api';
import { CLASS_LABELS, RACE_LABELS } from '../../core/i18n/labels';
import { genericMessage, toProblem } from '../../core/http/problem';

/** The characters of the user, with the deletion. Mobile first: one column, then two and three. */
@Component({
  selector: 'dnd-character-list-page',
  imports: [Alert, Badge, Button, Card, Dialog, Icon, RouterLink],
  template: `
    <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
      <h1 #heading tabindex="-1" class="text-2xl focus:outline-none">I miei personaggi</h1>
      <a uiButton routerLink="/characters/new" class="w-full sm:w-auto">
        <ui-icon [svg]="newIcon" />
        Nuovo personaggio
      </a>
    </div>
    <p class="sr-only" aria-live="polite">{{ status() }}</p>

    @if (characters.error()) {
      <ui-alert class="mt-4" variant="error" title="Elenco non disponibile">
        Non è stato possibile caricare i personaggi.
        <button
          uiButton
          variant="secondary"
          type="button"
          class="mt-3 w-full sm:w-auto"
          (click)="characters.reload()"
        >
          Riprova
        </button>
      </ui-alert>
    } @else if (characters.isLoading() && !characters.hasValue()) {
      <p class="mt-4 text-fg-muted" role="status">Caricamento dei personaggi…</p>
    } @else if (sorted().length === 0) {
      <ui-card class="mt-4">
        <p>Non hai ancora creato personaggi.</p>
      </ui-card>
    } @else {
      <ul
        class="mt-4 grid gap-3 sm:grid-cols-2 lg:grid-cols-3"
        [attr.aria-busy]="characters.isLoading() || null"
      >
        @for (character of sorted(); track character.id) {
          <li>
            <ui-card class="flex h-full flex-col gap-3">
              <div class="grid gap-1">
                <h2 class="text-lg wrap-break-word">{{ character.name }}</h2>
                <p class="text-fg-muted">{{ describe(character) }}</p>
              </div>
              @if (character.campaignId) {
                <ui-badge class="self-start" variant="info">In campagna</ui-badge>
              }
              <div class="mt-auto flex flex-col gap-2 pt-2 sm:flex-row sm:justify-end">
                <a
                  uiButton
                  variant="secondary"
                  class="w-full sm:w-auto"
                  [routerLink]="['/characters', character.id, 'edit']"
                >
                  <ui-icon [svg]="editIcon" />
                  Modifica <span class="sr-only">{{ character.name }}</span>
                </a>
                <button
                  uiButton
                  variant="secondary"
                  type="button"
                  class="w-full sm:w-auto"
                  (click)="askDelete(character)"
                >
                  <ui-icon [svg]="deleteIcon" />
                  Elimina <span class="sr-only">{{ character.name }}</span>
                </button>
              </div>
            </ui-card>
          </li>
        }
      </ul>
    }

    <ui-dialog
      [heading]="'Eliminare ' + (pendingDelete()?.name ?? '') + '?'"
      [open]="pendingDelete() !== null"
      (openChange)="$event || closeDialog()"
      (closed)="afterDialogClosed()"
    >
      <p>
        Verranno eliminati anche inventario, attacchi, incantesimi e privilegi, e il personaggio
        uscirà dalla sua campagna. L'operazione non si può annullare.
      </p>
      @if (deleteError(); as message) {
        <ui-alert class="mt-3" variant="error">{{ message }}</ui-alert>
      }
      <button
        dialogActions
        uiButton
        variant="secondary"
        type="button"
        autofocus
        (click)="closeDialog()"
      >
        Annulla
      </button>
      <button
        dialogActions
        uiButton
        variant="danger"
        type="button"
        [loading]="deleting()"
        [disabled]="deleting()"
        (click)="confirmDelete()"
      >
        Elimina
      </button>
    </ui-dialog>
  `,
})
export class CharacterListPage {
  protected readonly deleteIcon = lucideTrash2;
  protected readonly editIcon = lucidePencil;
  protected readonly newIcon = lucidePlus;
  private readonly api = inject(CharactersService);
  private readonly heading = viewChild.required<ElementRef<HTMLElement>>('heading');

  protected readonly characters = this.api.listMyCharactersResource();
  protected readonly sorted = computed(() =>
    [...(this.characters.value() ?? [])].sort((a, b) => a.name.localeCompare(b.name, 'it')),
  );

  protected readonly pendingDelete = signal<CharacterSummary | null>(null);
  protected readonly deleting = signal(false);
  protected readonly deleteError = signal<string | null>(null);
  /** Announced by screen readers (aria-live). */
  protected readonly status = signal('');

  protected describe(character: CharacterSummary): string {
    return `${RACE_LABELS[character.race]} · ${CLASS_LABELS[character.characterClass]} ${character.level}`;
  }

  protected askDelete(character: CharacterSummary): void {
    this.deleteError.set(null);
    this.pendingDelete.set(character);
  }

  private focusHeadingAfterClose = false;

  protected closeDialog(): void {
    if (!this.deleting()) {
      this.pendingDelete.set(null);
    }
  }

  protected async confirmDelete(): Promise<void> {
    const character = this.pendingDelete();
    if (character === null) {
      return;
    }
    this.deleting.set(true);
    this.deleteError.set(null);
    try {
      await firstValueFrom(this.api.deleteCharacter({ id: character.id }));
      this.deleted(character);
    } catch (error) {
      const problem = toProblem(error);
      if (problem.status === 404) {
        // Already gone (e.g. deleted from another tab): the list is just out of date.
        this.deleted(character);
      } else if (problem.status === 409) {
        this.deleteError.set(
          'Il personaggio è stato modificato nel frattempo. Controlla e riprova.',
        );
        this.characters.reload();
      } else {
        this.deleteError.set(genericMessage(problem));
      }
    } finally {
      this.deleting.set(false);
    }
  }

  private deleted(character: CharacterSummary): void {
    this.pendingDelete.set(null);
    this.status.set(`${character.name} eliminato.`);
    this.characters.reload();
    this.focusHeadingAfterClose = true;
  }

  /** The button that opened the dialog is gone after a deletion: the focus goes to the heading. */
  protected afterDialogClosed(): void {
    if (this.focusHeadingAfterClose) {
      this.focusHeadingAfterClose = false;
      this.heading().nativeElement.focus();
    }
  }
}
