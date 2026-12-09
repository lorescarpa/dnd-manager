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

export type TextFieldType = 'text' | 'email' | 'password';

/**
 * Text input with a visible label, a hint and the errors under the field. It implements the
 * Signal Forms contract, so `[formField]` binds value, errors and state. The errors are shown
 * once the field is touched (Signal Forms marks every field as touched on submit).
 */
@Component({
  selector: 'ui-text-field',
  host: { class: 'grid gap-1' },
  template: `
    <label class="text-sm font-semibold" [for]="id">
      {{ label() }}
      @if (required()) {
        <span class="text-fg-muted" aria-hidden="true">*</span>
      }
    </label>
    <input
      #nativeInput
      class="min-h-11 rounded-lg border bg-surface-muted px-3 text-base text-fg placeholder:text-fg-muted
        focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring
        disabled:cursor-not-allowed disabled:opacity-50"
      [class.border-input-border]="!showErrors()"
      [class.border-danger-soft]="showErrors()"
      [id]="id"
      [type]="type()"
      [attr.name]="name() || null"
      [attr.autocomplete]="autocomplete() || null"
      [value]="value()"
      [disabled]="disabled()"
      [required]="required()"
      [attr.aria-invalid]="showErrors() || null"
      [attr.aria-describedby]="describedBy()"
      (input)="value.set(nativeInput.value)"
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
export class TextField implements FormValueControl<string> {
  protected readonly id = `ui-text-field-${nextId++}`;

  readonly label = input.required<string>();
  readonly type = input<TextFieldType>('text');
  readonly autocomplete = input<string>();
  readonly hint = input<string>();

  readonly value = model('');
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
}
