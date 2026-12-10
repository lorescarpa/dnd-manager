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
import { NgpDescription, NgpError, NgpFormField, NgpLabel } from 'ng-primitives/form-field';
import { NgpInput } from 'ng-primitives/input';

export type TextFieldType = 'text' | 'email' | 'password';

/**
 * Text input with a visible label, a hint and the errors under the field. The `ngpFormField`
 * primitives link label, hint and errors to the input (`for`, `aria-describedby`) and, with
 * `[formField]`, set `aria-invalid` once the field is touched. It implements the Signal Forms
 * contract, so `[formField]` binds value, errors and state; the errors are shown once the field
 * is touched (Signal Forms marks every field as touched on submit).
 */
@Component({
  selector: 'ui-text-field',
  imports: [NgpLabel, NgpInput, NgpDescription, NgpError],
  hostDirectives: [NgpFormField],
  host: { class: 'grid content-start gap-1' },
  template: `
    <label ngpLabel class="text-sm font-semibold">
      {{ label() }}
      @if (required()) {
        <span class="text-fg-muted" aria-hidden="true">*</span>
      }
    </label>
    <input
      #nativeInput
      ngpInput
      class="min-h-11 rounded-lg border bg-surface-muted px-3 text-base text-fg placeholder:text-fg-muted
        focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring
        data-disabled:cursor-not-allowed data-disabled:opacity-50"
      [class.border-input-border]="!showErrors()"
      [class.border-danger-soft]="showErrors()"
      [type]="type()"
      [attr.name]="name() || null"
      [attr.autocomplete]="autocomplete() || null"
      [value]="value()"
      [disabled]="disabled()"
      [required]="required()"
      (input)="value.set(nativeInput.value)"
      (blur)="touch.emit()"
    />
    @if (hint()) {
      <p ngpDescription class="text-sm text-fg-muted">{{ hint() }}</p>
    }
    @if (showErrors()) {
      <ul ngpError class="text-sm text-danger-soft">
        @for (error of errors(); track $index) {
          <li>{{ error.message }}</li>
        }
      </ul>
    }
  `,
})
export class TextField implements FormValueControl<string> {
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

  focus(options?: FocusOptions): void {
    this.nativeInput().nativeElement.focus(options);
  }
}
