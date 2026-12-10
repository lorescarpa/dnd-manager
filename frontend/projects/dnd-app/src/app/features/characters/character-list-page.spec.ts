import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CharacterSummary } from '../../api';
import { CharacterListPage } from './character-list-page';
import { http, provideTestApp, settle } from '../../testing/test-helpers';

const THORIN: CharacterSummary = {
  id: '11111111-1111-1111-1111-111111111111',
  name: 'Thorin',
  race: 'DWARF',
  characterClass: 'FIGHTER',
  level: 5,
  campaignId: null,
};
const MIRA: CharacterSummary = {
  id: '22222222-2222-2222-2222-222222222222',
  name: 'Mira',
  race: 'HUMAN',
  characterClass: 'CLERIC',
  level: 3,
  campaignId: '33333333-3333-3333-3333-333333333333',
};

describe('CharacterListPage', () => {
  let fixture: ComponentFixture<CharacterListPage>;
  let page: HTMLElement;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: provideTestApp() });
    fixture = TestBed.createComponent(CharacterListPage);
    page = fixture.nativeElement as HTMLElement;
  });

  afterEach(() => http().verify());

  /** Renders and answers the list request (whenStable would wait for the open request). */
  async function load(characters: CharacterSummary[]): Promise<void> {
    TestBed.tick();
    http().expectOne('/api/characters').flush(characters);
    await fixture.whenStable();
  }

  function cards(): HTMLElement[] {
    return Array.from(page.querySelectorAll('li'));
  }

  function button(root: HTMLElement, text: string): HTMLButtonElement {
    return Array.from(root.querySelectorAll('button')).find((b) => b.textContent?.includes(text))!;
  }

  /** The dialog opens and closes in an overlay at the end of the document, asynchronously. */
  async function settleOverlay(): Promise<void> {
    for (let i = 0; i < 5; i++) {
      await settle();
      await fixture.whenStable();
    }
  }

  function isDialogOpen(): boolean {
    return document.querySelector('[role="dialog"]') !== null;
  }

  async function askDeleteOf(index: number): Promise<HTMLElement> {
    button(cards()[index], 'Elimina').click();
    await settleOverlay();
    return document.querySelector<HTMLElement>('[role="dialog"]')!;
  }

  it('links the creation and the editing of each character', async () => {
    await load([THORIN]);

    expect(page.querySelector('a[href="/characters/new"]')?.textContent).toContain(
      'Nuovo personaggio',
    );
    const edit = cards()[0].querySelector('a')!;
    expect(edit.getAttribute('href')).toBe(`/characters/${THORIN.id}/edit`);
    expect(edit.textContent?.replace(/\s+/g, ' ').trim()).toBe('Modifica Thorin');
  });

  it('lists the characters by name, in Italian', async () => {
    await load([THORIN, MIRA]);

    expect(cards().map((card) => card.querySelector('h2')?.textContent)).toEqual([
      'Mira',
      'Thorin',
    ]);
    expect(cards()[1].textContent).toContain('Nano · Guerriero 5');
    expect(cards()[0].querySelector('ui-badge')?.textContent).toContain('In campagna');
    expect(cards()[1].querySelector('ui-badge')).toBeNull();
  });

  it('names the character in the delete button for screen readers', async () => {
    await load([THORIN]);

    expect(button(cards()[0], 'Elimina').textContent?.replace(/\s+/g, ' ').trim()).toBe(
      'Elimina Thorin',
    );
  });

  it('shows the loading and then the empty state', async () => {
    TestBed.tick();
    expect(page.textContent).toContain('Caricamento dei personaggi');

    http().expectOne('/api/characters').flush([]);
    await fixture.whenStable();

    expect(page.textContent).toContain('Non hai ancora creato personaggi.');
  });

  it('offers to retry when the list cannot be loaded', async () => {
    TestBed.tick();
    http().expectOne('/api/characters').flush(null, { status: 500, statusText: 'Server Error' });
    await fixture.whenStable();
    expect(page.querySelector('ui-alert')?.textContent).toContain('Non è stato possibile caricare');

    button(page, 'Riprova').click();
    await load([THORIN]);

    expect(cards()).toHaveLength(1);
  });

  it('deletes after the confirmation and reloads the list', async () => {
    await load([THORIN, MIRA]);
    const dialog = await askDeleteOf(1);
    expect(isDialogOpen()).toBe(true);
    expect(dialog.querySelector('h2')?.textContent?.trim()).toBe('Eliminare Thorin?');

    button(dialog, 'Elimina').click();
    const request = http().expectOne(`/api/characters/${THORIN.id}`);
    expect(request.request.method).toBe('DELETE');
    request.flush(null, { status: 204, statusText: 'No Content' });
    await settle();
    await load([MIRA]);
    await settleOverlay();

    expect(isDialogOpen()).toBe(false);
    expect(cards()).toHaveLength(1);
    expect(page.querySelector('[aria-live]')?.textContent).toBe('Thorin eliminato.');
    expect(document.activeElement).toBe(page.querySelector('h1'));
  });

  it('does nothing when the deletion is cancelled', async () => {
    await load([THORIN]);
    const dialog = await askDeleteOf(0);

    button(dialog, 'Annulla').click();
    await settleOverlay();

    expect(isDialogOpen()).toBe(false);
    http().expectNone(`/api/characters/${THORIN.id}`);
  });

  it('treats a character already deleted as deleted', async () => {
    await load([THORIN]);
    const dialog = await askDeleteOf(0);

    button(dialog, 'Elimina').click();
    http()
      .expectOne(`/api/characters/${THORIN.id}`)
      .flush(null, { status: 404, statusText: 'Not Found' });
    await settle();
    await load([]);
    await settleOverlay();

    expect(isDialogOpen()).toBe(false);
  });

  it('keeps the dialog open with a message on a conflict, and reloads the list', async () => {
    await load([THORIN]);
    const dialog = await askDeleteOf(0);

    button(dialog, 'Elimina').click();
    http()
      .expectOne(`/api/characters/${THORIN.id}`)
      .flush(null, { status: 409, statusText: 'Conflict' });
    await settle();
    await load([THORIN]);

    expect(isDialogOpen()).toBe(true);
    expect(dialog.querySelector('ui-alert')?.textContent).toContain('modificato nel frattempo');
  });
});
