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
import { lucideCheck } from '@ng-icons/lucide';
import { NgpCheckbox } from 'ng-primitives/checkbox';
import { NgpDescription, NgpError, NgpFormField, NgpLabel } from 'ng-primitives/form-field';
import { Icon } from '../icon/icon';

/**
 * Checkbox on the `ngpCheckbox` primitive: a `role="checkbox"` button drawn with the design
 * tokens, toggled by click, Space and a click on the label; the whole row is a 44px target. It
 * implements the Signal Forms checkbox contract, so `[formField]` binds checked, errors and state.
 */
@Component({
  selector: 'ui-checkbox',
  imports: [Icon, NgpCheckbox, NgpLabel, NgpDescription, NgpError],
  hostDirectives: [NgpFormField],
  host: { class: 'grid content-start gap-1' },
  template: `
    <div class="flex min-h-11 items-center gap-3">
      <button
        #control
        ngpCheckbox
        type="button"
        class="inline-flex size-5 shrink-0 cursor-pointer items-center justify-center rounded border
          border-input-border bg-surface-muted text-on-primary transition-colors duration-150
          data-checked:border-primary data-checked:bg-primary
          data-focus-visible:outline-2 data-focus-visible:outline-offset-2 data-focus-visible:outline-ring
          data-disabled:cursor-not-allowed data-disabled:opacity-50"
        [class.border-danger-soft]="showErrors()"
        [ngpCheckboxChecked]="checked()"
        [ngpCheckboxDisabled]="disabled()"
        (ngpCheckboxCheckedChange)="checked.set($event)"
        (blur)="touch.emit()"
      >
        @if (checked()) {
          <ui-icon [svg]="checkIcon" size="0.875rem" />
        }
      </button>
      <label
        ngpLabel
        class="cursor-pointer data-disabled:cursor-not-allowed data-disabled:opacity-50"
      >
        {{ label() }}
      </label>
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
export class Checkbox implements FormCheckboxControl {
  protected readonly checkIcon = lucideCheck;

  readonly label = input.required<string>();
  readonly hint = input<string>();

  readonly checked = model(false);
  readonly errors = input<readonly ValidationError.WithOptionalFieldTree[]>([]);
  readonly touched = input(false, { transform: booleanAttribute });
  readonly disabled = input(false, { transform: booleanAttribute });
  readonly name = input('');
  readonly touch = output<void>();

  private readonly control = viewChild.required<ElementRef<HTMLButtonElement>>('control');

  /** A checkbox shows its errors at once: a click is already a deliberate change. */
  protected readonly showErrors = computed(() => this.errors().length > 0);

  focus(options?: FocusOptions): void {
    this.control().nativeElement.focus(options);
  }
}
