import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { CharacterCreateRequest, CharacterUpdateRequest } from '../../api';
import { rogueSheet } from '../../testing/character-fixtures';
import { http, provideTestApp, settle, typeInto } from '../../testing/test-helpers';
import { CharacterFormPage } from './character-form-page';

const ID = '11111111-1111-1111-1111-111111111111';

describe('CharacterFormPage', () => {
  let fixture: ComponentFixture<CharacterFormPage>;
  let page: HTMLElement;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: provideTestApp() });
    fixture = TestBed.createComponent(CharacterFormPage);
    page = fixture.nativeElement as HTMLElement;
  });

  afterEach(() => http().verify());

  /** The control linked to the label that starts with the text. */
  function control<T extends HTMLElement>(label: string): T {
    const element = Array.from(page.querySelectorAll('label')).find((l) =>
      l.textContent?.trim().startsWith(label),
    );
    if (!element) {
      throw new Error(`No field "${label}"`);
    }
    return page.querySelector<T>(`#${element.htmlFor}`)!;
  }

  function choose(label: string, value: string): void {
    const select = control<HTMLSelectElement>(label);
    select.value = value;
    select.dispatchEvent(new Event('change'));
    select.dispatchEvent(new Event('blur'));
  }

  function button(text: string): HTMLButtonElement {
    return Array.from(page.querySelectorAll('button')).find((b) => b.textContent?.includes(text))!;
  }

  function alerts(): string {
    return Array.from(page.querySelectorAll('ui-alert'))
      .map((alert) => alert.textContent?.replace(/\s+/g, ' ').trim())
      .join(' | ');
  }

  async function submit(): Promise<void> {
    button(fixture.componentInstance['mode']() === 'create' ? 'Crea' : 'Salva').click();
    await settle();
  }

  async function openSheet(sheet = rogueSheet()): Promise<void> {
    fixture.componentRef.setInput('id', ID);
    TestBed.tick();
    http().expectOne(`/api/characters/${ID}`).flush(sheet);
    await fixture.whenStable();
  }

  describe('creation', () => {
    beforeEach(() => fixture.whenStable());

    it('creates the character and goes back to the list', async () => {
      typeInto(control('Nome'), 'Thorin');
      choose('Razza', 'DWARF');
      await fixture.whenStable();
      choose('Sottorazza', 'HILL_DWARF');
      choose('Classe', 'FIGHTER');
      choose('Allineamento', 'LAWFUL_GOOD');
      typeInto(control('PF massimi'), '12');
      control<HTMLInputElement>('Atletica').click();
      await fixture.whenStable();

      await submit();
      const request = http().expectOne({ method: 'POST', url: '/api/characters' });
      const body = request.request.body as CharacterCreateRequest;
      expect(body).toMatchObject({
        name: 'Thorin',
        race: 'DWARF',
        subrace: 'HILL_DWARF',
        characterClass: 'FIGHTER',
        level: 1,
        alignment: 'LAWFUL_GOOD',
        maxHp: 12,
        skillProficiencies: ['ATHLETICS'],
      });
      expect(body.speed).toBeUndefined();
      request.flush(rogueSheet({ name: 'Thorin' }));
      await settle();

      expect(TestBed.inject(Router).url).toBe('/');
      expect(fixture.componentInstance.hasUnsavedChanges()).toBe(false);
    });

    it('sends nothing while invalid and focuses the first error', async () => {
      await submit();
      await fixture.whenStable();

      http().expectNone('/api/characters');
      expect(document.activeElement).toBe(control('Nome'));
      expect(page.textContent).toContain('Inserisci il nome.');
    });

    it('shows the subrace and the draconic ancestry only for their races', async () => {
      const labels = () => Array.from(page.querySelectorAll('label')).map((l) => l.textContent);

      choose('Razza', 'HUMAN');
      await fixture.whenStable();
      expect(labels().some((l) => l?.includes('Sottorazza'))).toBe(false);

      choose('Razza', 'ELF');
      await fixture.whenStable();
      expect(
        Array.from(control<HTMLSelectElement>('Sottorazza').options).map((o) => o.value),
      ).toEqual(['', 'HIGH_ELF']);

      choose('Razza', 'DRAGONBORN');
      await fixture.whenStable();
      expect(labels().some((l) => l?.includes('Discendenza draconica'))).toBe(true);
    });

    it('shows the modifier of each ability score', async () => {
      typeInto(control('Destrezza'), '17');
      await fixture.whenStable();

      expect(control('Destrezza').getAttribute('aria-describedby')).not.toBeNull();
      expect(page.textContent).toContain('Modificatore +3');
    });

    it('knows when there are unsaved changes', async () => {
      expect(fixture.componentInstance.hasUnsavedChanges()).toBe(false);

      typeInto(control('Nome'), 'Thorin');
      await fixture.whenStable();

      expect(fixture.componentInstance.hasUnsavedChanges()).toBe(true);
    });
  });

  describe('editing', () => {
    it('fills the form from the sheet', async () => {
      await openSheet();

      expect(page.querySelector('h1')?.textContent).toContain('Modifica Mira');
      expect(control<HTMLInputElement>('Nome').value).toBe('Mira');
      expect(control<HTMLSelectElement>('Classe').value).toBe('ROGUE');
      expect(control<HTMLInputElement>('Furtività').checked).toBe(true);
      expect(
        Array.from(page.querySelectorAll('legend')).map((l) => l.textContent?.trim()),
      ).toContain('Maestria');
    });

    it('saves with the version and keeps the lists the form does not show', async () => {
      await openSheet();
      typeInto(control('PF attuali'), '25');
      await fixture.whenStable();

      await submit();
      const request = http().expectOne({ method: 'PUT', url: `/api/characters/${ID}` });
      const body = request.request.body as CharacterUpdateRequest;
      expect(body.currentHp).toBe(25);
      expect(body.version).toBe(7);
      expect(body.inventory).toEqual([{ name: 'Corda', quantity: 1, notes: undefined }]);
      expect(body.customFeatures[0].id).toBe('c1111111-1111-1111-1111-111111111111');
      request.flush(rogueSheet({ currentHp: 25, version: 8 }));
      await settle();
      await fixture.whenStable();

      expect(alerts()).toContain('Modifiche salvate.');
      expect(fixture.componentInstance.hasUnsavedChanges()).toBe(false);
      expect(control<HTMLInputElement>('PF attuali').value).toBe('25');
    });

    it('offers to reload the sheet after a conflict', async () => {
      await openSheet();

      await submit();
      http()
        .expectOne({ method: 'PUT', url: `/api/characters/${ID}` })
        .flush({ status: 409, title: 'Conflict' }, { status: 409, statusText: 'Conflict' });
      await settle();
      await fixture.whenStable();
      expect(alerts()).toContain('La scheda è cambiata');

      button('Ricarica la scheda').click();
      TestBed.tick();
      http()
        .expectOne(`/api/characters/${ID}`)
        .flush(rogueSheet({ name: 'Mira la Rossa' }));
      await fixture.whenStable();

      expect(alerts()).not.toContain('La scheda è cambiata');
      expect(control<HTMLInputElement>('Nome').value).toBe('Mira la Rossa');
    });

    it('puts the errors of a 400 on their fields', async () => {
      await openSheet();

      await submit();
      http()
        .expectOne({ method: 'PUT', url: `/api/characters/${ID}` })
        .flush(
          {
            status: 400,
            title: 'Bad Request',
            errors: [
              { field: 'currentHp', message: 'must be at most 16' },
              { field: 'spells[0].spell', message: 'is not in the class list' },
            ],
          },
          { status: 400, statusText: 'Bad Request' },
        );
      await settle();
      await fixture.whenStable();

      const currentHp = control('PF attuali');
      expect(currentHp.getAttribute('aria-invalid')).toBe('true');
      expect(currentHp.parentElement?.textContent).toContain('Valore non accettato.');
      expect(alerts()).toContain('controlla i campi segnalati');
      expect(alerts()).toContain('incantesimi');
    });

    it('says when the character does not exist', async () => {
      fixture.componentRef.setInput('id', ID);
      TestBed.tick();
      http()
        .expectOne(`/api/characters/${ID}`)
        .flush({ status: 404, title: 'Not Found' }, { status: 404, statusText: 'Not Found' });
      await fixture.whenStable();

      expect(alerts()).toContain('Personaggio non trovato');
      expect(page.querySelector('form')).toBeNull();
    });
  });
});
