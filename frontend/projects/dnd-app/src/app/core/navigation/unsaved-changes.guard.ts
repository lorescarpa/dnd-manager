import { CanDeactivateFn } from '@angular/router';

/** A page that may hold changes the user has not saved yet. */
export interface HasUnsavedChanges {
  hasUnsavedChanges(): boolean;
}

export const UNSAVED_CHANGES_QUESTION =
  'Ci sono modifiche non salvate. Vuoi uscire senza salvarle?';

/** Asks before leaving a page with unsaved changes (the native dialog, accessible everywhere). */
export const unsavedChangesGuard: CanDeactivateFn<HasUnsavedChanges> = (page) =>
  !page.hasUnsavedChanges() || window.confirm(UNSAVED_CHANGES_QUESTION);
