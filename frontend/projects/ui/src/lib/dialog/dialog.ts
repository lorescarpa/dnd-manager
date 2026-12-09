import { Component, ElementRef, effect, input, model, viewChild } from '@angular/core';

let nextId = 0;

/**
 * Modal dialog on the native `<dialog>`: the browser handles the focus trap, Esc and the inert
 * page behind. `open` is two-way: closing with Esc or a click on the backdrop sets it to false.
 * The buttons go in the `[dialogActions]` slot; on phones they are stacked, full width.
 */
@Component({
  selector: 'ui-dialog',
  template: `
    <dialog
      #dialog
      class="m-auto w-[calc(100%-2rem)] max-w-md rounded-lg border border-divider bg-surface p-0 text-fg
        backdrop:bg-canvas/80"
      [attr.aria-labelledby]="titleId"
      (close)="open.set(false)"
      (click)="closeOnBackdrop($event)"
    >
      <div class="grid gap-4 p-5">
        <h2 class="text-lg" [id]="titleId">{{ heading() }}</h2>
        <div class="text-fg-muted"><ng-content /></div>
        <div class="flex flex-col-reverse gap-2 sm:flex-row sm:justify-end">
          <ng-content select="[dialogActions]" />
        </div>
      </div>
    </dialog>
  `,
})
export class Dialog {
  protected readonly titleId = `ui-dialog-${nextId++}`;

  readonly heading = input.required<string>();
  readonly open = model(false);

  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  constructor() {
    effect(() => {
      const element = this.dialog().nativeElement;
      if (this.open() && !element.open) {
        element.showModal();
      } else if (!this.open() && element.open) {
        element.close();
      }
    });
  }

  /** A click on the dialog element itself (not on its content) is a click on the backdrop. */
  protected closeOnBackdrop(event: MouseEvent): void {
    if (event.target === this.dialog().nativeElement) {
      this.open.set(false);
    }
  }
}
