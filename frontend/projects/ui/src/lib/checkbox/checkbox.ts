import {
  Component,
  ElementRef,
  booleanAttribute,
  computed,
  input,
  model,
  output,
  viewChild,
} from '@angular/core';
import type { FormCheckboxControl, ValidationError } from '@angular/forms/signals';

let nextId = 0;

/**
 * Checkbox with its label, a 44px tall target and the errors under it. It implements the Signal
 * Forms checkbox contract, so `[formField]` binds checked, errors and state.
 */
@Component({
  selector: 'ui-checkbox',
  host: { class: 'grid content-start gap-1' },
  template: `
    <label class="flex min-h-11 cursor-pointer items-center gap-3" [for]="id">
      <input
        #nativeInput
        type="checkbox"
        class="size-5 shrink-0 cursor-pointer accent-primary
          focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring
          disabled:cursor-not-allowed"
        [id]="id"
        [attr.name]="name() || null"
        [checked]="checked()"
        [disabled]="disabled()"
        [attr.aria-invalid]="showErrors() || null"
        [attr.aria-describedby]="describedBy()"
        (change)="checked.set(nativeInput.checked)"
        (blur)="touch.emit()"
      />
      <span [class.opacity-50]="disabled()">{{ label() }}</span>
    </label>
    @if (hint()) {
      <p class="text-sm text-fg-muted" [id]="id + '-hint'">{{ hint() }}</p>
    }
    @if (showErrors()) {
      <ul class="text-sm text-danger-soft" [id]="id + '-errors'">
        @for (error of errors(); track $index) {
          <li>{{ error.message }}</li>
        }
      </ul>
    }
  `,
})
export class Checkbox implements FormCheckboxControl {
  protected readonly id = `ui-checkbox-${nextId++}`;

  readonly label = input.required<string>();
  readonly hint = input<string>();

  readonly checked = model(false);
  readonly errors = input<readonly ValidationError.WithOptionalFieldTree[]>([]);
  readonly touched = input(false, { transform: booleanAttribute });
  readonly disabled = input(false, { transform: booleanAttribute });
  readonly name = input('');
  readonly touch = output<void>();

  private readonly nativeInput = viewChild.required<ElementRef<HTMLInputElement>>('nativeInput');

  /** A checkbox shows its errors at once: a click is already a deliberate change. */
  protected readonly showErrors = computed(() => this.errors().length > 0);
  protected readonly describedBy = computed(
    () =>
      [this.hint() ? `${this.id}-hint` : '', this.showErrors() ? `${this.id}-errors` : '']
        .filter(Boolean)
        .join(' ') || null,
  );

  focus(options?: FocusOptions): void {
    this.nativeInput().nativeElement.focus(options);
  }
}
