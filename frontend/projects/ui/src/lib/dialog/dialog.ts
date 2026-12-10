import {
  Component,
  DestroyRef,
  TemplateRef,
  ViewContainerRef,
  effect,
  inject,
  input,
  model,
  output,
  untracked,
  viewChild,
} from '@angular/core';
import {
  NgpDialog,
  NgpDialogDescription,
  NgpDialogManager,
  NgpDialogOverlay,
  NgpDialogContext,
  NgpDialogRef,
  NgpDialogTitle,
} from 'ng-primitives/dialog';

/**
 * Modal dialog on the `ngpDialog` primitives: rendered in an overlay at the end of the page, with
 * the focus trap (the first `[autofocus]` element gets the focus), Esc, the click outside, the
 * page scroll locked and the focus back to the opener on close. `open` is two-way: every way of
 * closing sets it to false. `closed` fires once the dialog has left the page and the focus has
 * been restored: the place to move the focus when the opener is gone. The buttons go in the `[dialogActions]` slot; on phones they are
 * stacked, full width.
 */
@Component({
  selector: 'ui-dialog',
  imports: [NgpDialog, NgpDialogOverlay, NgpDialogTitle, NgpDialogDescription],
  template: `
    <ng-template #content>
      <div
        ngpDialogOverlay
        class="fixed inset-0 z-50 grid place-items-center overflow-y-auto bg-canvas/80 p-4"
      >
        <div
          ngpDialog
          class="grid w-full max-w-md gap-4 rounded-lg border border-divider bg-surface p-5 text-fg
            shadow-lg shadow-black/40 focus:outline-none"
        >
          <h2 ngpDialogTitle class="text-lg">{{ heading() }}</h2>
          <div ngpDialogDescription class="text-fg-muted"><ng-content /></div>
          <div class="flex flex-col-reverse gap-2 sm:flex-row sm:justify-end">
            <ng-content select="[dialogActions]" />
          </div>
        </div>
      </div>
    </ng-template>
  `,
})
export class Dialog {
  readonly heading = input.required<string>();
  readonly open = model(false);
  readonly closed = output<void>();

  private readonly manager = inject(NgpDialogManager);
  private readonly viewContainerRef = inject(ViewContainerRef);
  private readonly content = viewChild.required<TemplateRef<NgpDialogContext>>('content');
  private dialogRef: NgpDialogRef | null = null;

  constructor() {
    effect(() => {
      const open = this.open();
      untracked(() => (open ? this.show() : this.hide()));
    });
    inject(DestroyRef).onDestroy(() => this.hide());
  }

  private show(): void {
    if (this.dialogRef) {
      return;
    }
    const ref = this.manager.open(this.content(), { viewContainerRef: this.viewContainerRef });
    this.dialogRef = ref;
    ref.closed.subscribe(() => {
      this.dialogRef = null;
      this.open.set(false);
    });
    ref.afterClosed$.subscribe(() => this.closed.emit());
  }

  private hide(): void {
    void this.dialogRef?.close();
  }
}
