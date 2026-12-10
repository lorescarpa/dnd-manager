import { Component, signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Dialog } from './dialog';

@Component({
  imports: [Dialog],
  template: `
    <button type="button" (click)="open.set(true)">Apri</button>
    <ui-dialog heading="Eliminare Thorin?" [(open)]="open" (closed)="closedCount = closedCount + 1">
      L'operazione non si può annullare.
      <button dialogActions type="button" autofocus>Annulla</button>
    </ui-dialog>
  `,
})
class Host {
  readonly open = signal(false);
  closedCount = 0;
}

/** Opening and closing go through the overlay, asynchronously. */
async function settle(fixture: ComponentFixture<unknown>): Promise<void> {
  for (let i = 0; i < 5; i++) {
    await new Promise((resolve) => setTimeout(resolve));
    await fixture.whenStable();
  }
}

function dialog(): HTMLElement | null {
  return document.querySelector('[role="dialog"]');
}

async function renderOpen() {
  const fixture = TestBed.createComponent(Host);
  await fixture.whenStable();
  fixture.componentInstance.open.set(true);
  await settle(fixture);
  return fixture;
}

describe('Dialog', () => {
  afterEach(() => document.querySelectorAll('[ngpdialogoverlay]').forEach((node) => node.remove()));

  it('is a modal named by its heading, with content and actions', async () => {
    await renderOpen();
    const heading = dialog()!.querySelector('h2')!;

    expect(dialog()!.getAttribute('aria-modal')).toBe('true');
    expect(dialog()!.getAttribute('aria-labelledby')).toBe(heading.id);
    expect(heading.textContent?.trim()).toBe('Eliminare Thorin?');
    expect(dialog()!.textContent).toContain("L'operazione non si può annullare.");
    expect(dialog()!.querySelector('button')?.textContent).toBe('Annulla');
  });

  it('moves the focus to the autofocus element', async () => {
    await renderOpen();

    expect(document.activeElement?.textContent).toBe('Annulla');
  });

  it('opens and closes following open', async () => {
    const fixture = TestBed.createComponent(Host);
    await fixture.whenStable();
    expect(dialog()).toBeNull();

    fixture.componentInstance.open.set(true);
    await settle(fixture);
    expect(dialog()).not.toBeNull();

    fixture.componentInstance.open.set(false);
    await settle(fixture);
    expect(dialog()).toBeNull();
  });

  it('sets open to false when closed with Esc', async () => {
    const fixture = await renderOpen();

    document.activeElement!.dispatchEvent(
      new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }),
    );
    await settle(fixture);

    expect(fixture.componentInstance.open()).toBe(false);
    expect(dialog()).toBeNull();
  });

  it('closes on a click outside, not on the content', async () => {
    const fixture = await renderOpen();

    dialog()!.querySelector('h2')!.click();
    await settle(fixture);
    expect(fixture.componentInstance.open()).toBe(true);

    // A real click starts with the pointer down on the overlay (a drag from the content does not close).
    const overlay = dialog()!.parentElement!;
    overlay.dispatchEvent(new MouseEvent('pointerdown', { bubbles: true }));
    overlay.click();
    await settle(fixture);
    expect(fixture.componentInstance.open()).toBe(false);
  });

  it('tells when it has left the page', async () => {
    const fixture = await renderOpen();
    expect(fixture.componentInstance.closedCount).toBe(0);

    fixture.componentInstance.open.set(false);
    await settle(fixture);

    expect(fixture.componentInstance.closedCount).toBe(1);
  });
});
