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
import type { FormValueControl, ValidationError } from '@angular/forms/signals';

let nextId = 0;

/**
 * Whole-number input with a visible label, a hint and the errors under the field. The value is
 * null while the field is empty. It implements the Signal Forms contract: `[formField]` binds
 * value, errors, state and the min and max of the schema.
 */
@Component({
  selector: 'ui-number-field',
  host: { class: 'grid content-start gap-1' },
  template: `
    <label class="text-sm font-semibold" [for]="id">
      {{ label() }}
      @if (required()) {
        <span class="text-fg-muted" aria-hidden="true">*</span>
      }
    </label>
    <input
      #nativeInput
      class="min-h-11 w-full rounded-lg border bg-surface-muted px-3 text-base text-fg tabular-nums
        focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring
        disabled:cursor-not-allowed disabled:opacity-50"
      [class.border-input-border]="!showErrors()"
      [class.border-danger-soft]="showErrors()"
      [id]="id"
      type="number"
      inputmode="numeric"
      step="1"
      [attr.name]="name() || null"
      [attr.min]="min() ?? null"
      [attr.max]="max() ?? null"
      [value]="value() ?? ''"
      [disabled]="disabled()"
      [required]="required()"
      [attr.aria-invalid]="showErrors() || null"
      [attr.aria-describedby]="describedBy()"
      (input)="read(nativeInput.value)"
      (blur)="touch.emit()"
    />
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
export class NumberField implements FormValueControl<number | null> {
  protected readonly id = `ui-number-field-${nextId++}`;

  readonly label = input.required<string>();
  readonly hint = input<string>();

  readonly value = model<number | null>(null);
  readonly min = input<number>();
  readonly max = input<number>();
  readonly errors = input<readonly ValidationError.WithOptionalFieldTree[]>([]);
  readonly touched = input(false, { transform: booleanAttribute });
  readonly disabled = input(false, { transform: booleanAttribute });
  readonly required = input(false, { transform: booleanAttribute });
  readonly name = input('');
  readonly touch = output<void>();

  private readonly nativeInput = viewChild.required<ElementRef<HTMLInputElement>>('nativeInput');

  protected readonly showErrors = computed(() => this.touched() && this.errors().length > 0);
  protected readonly describedBy = computed(
    () =>
      [this.hint() ? `${this.id}-hint` : '', this.showErrors() ? `${this.id}-errors` : '']
        .filter(Boolean)
        .join(' ') || null,
  );

  focus(options?: FocusOptions): void {
    this.nativeInput().nativeElement.focus(options);
  }

  /** The browser gives an empty string for an empty or unreadable number. */
  protected read(raw: string): void {
    this.value.set(raw === '' ? null : Number(raw));
  }
}
