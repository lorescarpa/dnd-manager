import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import {
  HasUnsavedChanges,
  UNSAVED_CHANGES_QUESTION,
  unsavedChangesGuard,
} from './unsaved-changes.guard';

function leave(page: HasUnsavedChanges) {
  return TestBed.runInInjectionContext(() =>
    unsavedChangesGuard(
      page,
      {} as ActivatedRouteSnapshot,
      {} as RouterStateSnapshot,
      {} as RouterStateSnapshot,
    ),
  );
}

describe('unsavedChangesGuard', () => {
  afterEach(() => vi.restoreAllMocks());

  it('lets the user leave a page without changes', () => {
    const confirm = vi.spyOn(window, 'confirm');

    expect(leave({ hasUnsavedChanges: () => false })).toBe(true);
    expect(confirm).not.toHaveBeenCalled();
  });

  it('asks before leaving unsaved changes', () => {
    const confirm = vi.spyOn(window, 'confirm').mockReturnValue(false);

    expect(leave({ hasUnsavedChanges: () => true })).toBe(false);
    expect(confirm).toHaveBeenCalledWith(UNSAVED_CHANGES_QUESTION);
  });

  it('leaves when the user confirms', () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);

    expect(leave({ hasUnsavedChanges: () => true })).toBe(true);
  });
});
