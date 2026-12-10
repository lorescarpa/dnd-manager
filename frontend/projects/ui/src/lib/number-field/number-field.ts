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
import { lucideMinus, lucidePlus } from '@ng-icons/lucide';
import { NgpDescription, NgpError, NgpFormField, NgpLabel } from 'ng-primitives/form-field';
import {
  NgpNumberField,
  NgpNumberFieldDecrement,
  NgpNumberFieldIncrement,
  NgpNumberFieldInput,
} from 'ng-primitives/number-field';
import { Icon } from '../icon/icon';

/**
 * Whole-number field on the `ngpNumberField` primitive: a `spinbutton` with the − and + buttons
 * (44px targets), the arrow keys and only digits accepted. The value is null while empty and is
 * written when the field loses the focus or a button is pressed; it is kept within `min` and
 * `max`. It implements the Signal Forms contract: `[formField]` binds value, errors, state and the
 * min and max of the schema.
 */
@Component({
  selector: 'ui-number-field',
  imports: [
    Icon,
    NgpLabel,
    NgpDescription,
    NgpError,
    NgpNumberField,
    NgpNumberFieldInput,
    NgpNumberFieldDecrement,
    NgpNumberFieldIncrement,
  ],
  hostDirectives: [NgpFormField],
  host: { class: 'grid content-start gap-1' },
  template: `
    <label ngpLabel class="text-sm font-semibold">
      {{ label() }}
      @if (required()) {
        <span class="text-fg-muted" aria-hidden="true">*</span>
      }
    </label>
    <div
      ngpNumberField
      class="flex rounded-lg"
      [ngpNumberFieldValue]="value()"
      [ngpNumberFieldMin]="minimum()"
      [ngpNumberFieldMax]="maximum()"
      [ngpNumberFieldDisabled]="disabled()"
      (ngpNumberFieldValueChange)="value.set($event)"
    >
      <button
        ngpNumberFieldDecrement
        type="button"
        tabindex="-1"
        class="rounded-l-lg border inline-flex min-h-11 min-w-11 cursor-pointer items-center justify-center border-input-border bg-surface-muted text-fg transition-colors duration-150 data-hover:bg-surface data-focus-visible:outline-2 data-focus-visible:outline-offset-2 data-focus-visible:outline-ring data-disabled:cursor-not-allowed data-disabled:opacity-50"
        [attr.aria-label]="'Diminuisci ' + label()"
      >
        <ui-icon [svg]="minusIcon" />
      </button>
      <input
        #nativeInput
        ngpNumberFieldInput
        class="min-h-11 w-full min-w-0 border-y bg-surface-muted px-2 text-center text-base text-fg tabular-nums
          focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring
          data-disabled:cursor-not-allowed data-disabled:opacity-50"
        [class.border-input-border]="!showErrors()"
        [class.border-danger-soft]="showErrors()"
        [attr.name]="name() || null"
        [required]="required()"
        (blur)="touch.emit()"
      />
      <button
        ngpNumberFieldIncrement
        type="button"
        tabindex="-1"
        class="rounded-r-lg border inline-flex min-h-11 min-w-11 cursor-pointer items-center justify-center border-input-border bg-surface-muted text-fg transition-colors duration-150 data-hover:bg-surface data-focus-visible:outline-2 data-focus-visible:outline-offset-2 data-focus-visible:outline-ring data-disabled:cursor-not-allowed data-disabled:opacity-50"
        [attr.aria-label]="'Aumenta ' + label()"
      >
        <ui-icon [svg]="plusIcon" />
      </button>
    </div>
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
export class NumberField implements FormValueControl<number | null> {
  protected readonly minusIcon = lucideMinus;
  protected readonly plusIcon = lucidePlus;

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

  protected readonly minimum = computed(() => this.min() ?? -Infinity);
  protected readonly maximum = computed(() => this.max() ?? Infinity);
  protected readonly showErrors = computed(() => this.touched() && this.errors().length > 0);

  focus(options?: FocusOptions): void {
    this.nativeInput().nativeElement.focus(options);
  }
}
