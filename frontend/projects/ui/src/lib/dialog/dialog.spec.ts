import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Dialog } from './dialog';

@Component({
  imports: [Dialog],
  template: `
    <ui-dialog heading="Eliminare Thorin?" [(open)]="open">
      L'operazione non si può annullare.
      <button dialogActions type="button">Annulla</button>
    </ui-dialog>
  `,
})
class Host {
  readonly open = signal(false);
}

/** jsdom has no showModal(): open and close by the attribute, with the close event. */
beforeAll(() => {
  const prototype = HTMLDialogElement.prototype;
  prototype.showModal ??= function (this: HTMLDialogElement) {
    this.setAttribute('open', '');
  };
  prototype.close ??= function (this: HTMLDialogElement) {
    this.removeAttribute('open');
    this.dispatchEvent(new Event('close'));
  };
});

async function render() {
  const fixture = TestBed.createComponent(Host);
  await fixture.whenStable();
  const dialog = (fixture.nativeElement as HTMLElement).querySelector('dialog')!;
  return { fixture, dialog };
}

describe('Dialog', () => {
  it('is named by its heading and holds content and actions', async () => {
    const { dialog } = await render();
    const heading = dialog.querySelector('h2')!;

    expect(dialog.getAttribute('aria-labelledby')).toBe(heading.id);
    expect(heading.textContent).toBe('Eliminare Thorin?');
    expect(dialog.textContent).toContain("L'operazione non si può annullare.");
    expect(dialog.querySelector('button')?.textContent).toBe('Annulla');
  });

  it('opens and closes as a modal following open', async () => {
    const { fixture, dialog } = await render();
    expect(dialog.open).toBe(false);

    fixture.componentInstance.open.set(true);
    await fixture.whenStable();
    expect(dialog.open).toBe(true);

    fixture.componentInstance.open.set(false);
    await fixture.whenStable();
    expect(dialog.open).toBe(false);
  });

  it('sets open to false when the browser closes it (Esc)', async () => {
    const { fixture, dialog } = await render();
    fixture.componentInstance.open.set(true);
    await fixture.whenStable();

    dialog.close();
    await fixture.whenStable();

    expect(fixture.componentInstance.open()).toBe(false);
  });

  it('closes on a click on the backdrop, not on the content', async () => {
    const { fixture, dialog } = await render();
    fixture.componentInstance.open.set(true);
    await fixture.whenStable();

    dialog.querySelector('h2')!.click();
    await fixture.whenStable();
    expect(fixture.componentInstance.open()).toBe(true);

    dialog.click();
    await fixture.whenStable();
    expect(fixture.componentInstance.open()).toBe(false);
  });
});
