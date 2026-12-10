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
import { lucideCheck, lucideChevronDown } from '@ng-icons/lucide';
import { NgpDescription, NgpError, NgpFormField, NgpLabel } from 'ng-primitives/form-field';
import {
  NgpSelect,
  NgpSelectDropdown,
  NgpSelectOption,
  NgpSelectPortal,
} from 'ng-primitives/select';
import { Icon } from '../icon/icon';

export interface SelectOption {
  value: string;
  label: string;
}

/**
 * Select on the `ngpSelect` primitive: a `combobox` that opens a `listbox` drawn with the design
 * tokens, positioned under the field and flipped when there is no room (the primitive writes
 * `top` and `left`; the panel needs `position: absolute`). Keyboard: arrows, Enter,
 * Esc and type-ahead. The empty string means no choice: `placeholder` names it, and an optional
 * field lists it as the first option to clear the choice. It implements the Signal Forms contract,
 * so `[formField]` binds value, errors and state.
 */
@Component({
  selector: 'ui-select',
  imports: [
    Icon,
    NgpLabel,
    NgpDescription,
    NgpError,
    NgpSelect,
    NgpSelectDropdown,
    NgpSelectOption,
    NgpSelectPortal,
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
      #trigger
      ngpSelect
      class="flex min-h-11 w-full cursor-pointer items-center justify-between gap-2 rounded-lg border
        bg-surface-muted px-3 text-base text-fg
        focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring
        data-disabled:cursor-not-allowed data-disabled:opacity-50"
      [class.border-input-border]="!showErrors()"
      [class.border-danger-soft]="showErrors()"
      [attr.aria-required]="required() || null"
      [ngpSelectValue]="value()"
      [ngpSelectDisabled]="disabled()"
      [ngpSelectDropdownOffset]="4"
      (ngpSelectValueChange)="value.set($event)"
      (blur)="touch.emit()"
    >
      <span class="truncate" [class.text-fg-muted]="selectedLabel() === undefined">
        {{ selectedLabel() ?? placeholder() }}
      </span>
      <ui-icon class="text-fg-muted" [svg]="chevronIcon" />

      <div
        *ngpSelectPortal
        ngpSelectDropdown
        class="absolute z-50 max-h-72 w-(--ngp-select-width) overflow-y-auto rounded-lg border border-divider
          bg-surface p-1 shadow-lg shadow-black/40"
      >
        @if (!required()) {
          <div ngpSelectOption ngpSelectOptionValue="" [class]="optionClasses">
            <span class="text-fg-muted">{{ placeholder() }}</span>
          </div>
        }
        @for (option of options(); track option.value) {
          <div ngpSelectOption [ngpSelectOptionValue]="option.value" [class]="optionClasses">
            <span>{{ option.label }}</span>
            @if (option.value === value()) {
              <ui-icon class="text-primary-soft" [svg]="checkIcon" />
            }
          </div>
        }
      </div>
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
export class Select implements FormValueControl<string> {
  protected readonly chevronIcon = lucideChevronDown;
  protected readonly checkIcon = lucideCheck;
  protected readonly optionClasses =
    'flex min-h-11 cursor-pointer items-center justify-between gap-2 rounded-md px-3 ' +
    'data-active:bg-surface-muted data-selected:font-semibold';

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

  private readonly trigger = viewChild.required<ElementRef<HTMLElement>>('trigger');

  protected readonly selectedLabel = computed(
    () => this.options().find((option) => option.value === this.value())?.label,
  );
  protected readonly showErrors = computed(() => this.touched() && this.errors().length > 0);

  focus(options?: FocusOptions): void {
    this.trigger().nativeElement.focus(options);
  }
}
