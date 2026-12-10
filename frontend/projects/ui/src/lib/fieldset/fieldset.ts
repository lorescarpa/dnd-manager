import { Component, input } from '@angular/core';

/**
 * Section of a form: a native fieldset whose legend is the section title, so that screen readers
 * announce it with each field. The content goes in the default slot.
 */
@Component({
  selector: 'ui-fieldset',
  host: { class: 'block' },
  template: `
    <fieldset class="rounded-lg border border-divider bg-surface p-4 sm:p-6">
      <legend class="float-left mb-4 w-full font-heading text-lg tracking-wide">
        {{ legend() }}
      </legend>
      <div class="clear-both grid gap-4">
        @if (description()) {
          <p class="text-sm text-fg-muted">{{ description() }}</p>
        }
        <ng-content />
      </div>
    </fieldset>
  `,
})
export class Fieldset {
  readonly legend = input.required<string>();
  readonly description = input<string>();
}
