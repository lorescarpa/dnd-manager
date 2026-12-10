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

export interface SelectOption {
  value: string;
  label: string;
}

/**
 * Native select with a visible label, a hint and the errors under the field. The empty string
 * means no choice: `placeholder` names that first option. It implements the Signal Forms
 * contract, so `[formField]` binds value, errors and state.
 */
@Component({
  selector: 'ui-select',
  host: { class: 'grid content-start gap-1 px-3' },
  template: `
    <label class="text-sm font-semibold" [for]="id">
      {{ label() }}
      @if (required()) {
        <span class="text-fg-muted" aria-hidden="true">*</span>
      }
    </label>
    <select
      #nativeSelect
      class="min-h-11 w-full cursor-pointer rounded-lg border bg-surface-muted px-3 text-base text-fg
        focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring
        disabled:cursor-not-allowed disabled:opacity-50"
      [class.border-input-border]="!showErrors()"
      [class.border-danger-soft]="showErrors()"
      [id]="id"
      [attr.name]="name() || null"
      [disabled]="disabled()"
      [required]="required()"
      [attr.aria-invalid]="showErrors() || null"
      [attr.aria-describedby]="describedBy()"
      (change)="value.set(nativeSelect.value)"
      (blur)="touch.emit()"
    >
      <option value="" [selected]="value() === ''">{{ placeholder() }}</option>
      @for (option of options(); track option.value) {
        <option [value]="option.value" [selected]="option.value === value()">
          {{ option.label }}
        </option>
      }
    </select>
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
export class Select implements FormValueControl<string> {
  protected readonly id = `ui-select-${nextId++}`;

  readonly label = input.required<string>();
  readonly options = input.required<readonly SelectOption[]>();
  readonly placeholder = input('Seleziona…');
  readonly hint = input<string>();

  readonly value = model('');
  readonly errors = input<readonly ValidationError.WithOptionalFieldTree[]>([]);
  readonly touched = input(false, { transform: booleanAttribute });
  readonly disabled = input(false, { transform: booleanAttribute });
  readonly required = input(false, { transform: booleanAttribute });
  readonly name = input('');
  readonly touch = output<void>();

  private readonly nativeSelect = viewChild.required<ElementRef<HTMLSelectElement>>('nativeSelect');

  protected readonly showErrors = computed(() => this.touched() && this.errors().length > 0);
  protected readonly describedBy = computed(
    () =>
      [this.hint() ? `${this.id}-hint` : '', this.showErrors() ? `${this.id}-errors` : '']
        .filter(Boolean)
        .join(' ') || null,
  );

  focus(options?: FocusOptions): void {
    this.nativeSelect().nativeElement.focus(options);
  }
}
