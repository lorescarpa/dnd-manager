import { Component, computed, input } from '@angular/core';

export type AlertVariant = 'error' | 'warning' | 'success' | 'info';

// Literal class strings, so that Tailwind finds them when it scans the sources.
const BORDERS: Record<AlertVariant, string> = {
  error: 'border-danger-soft',
  warning: 'border-warning-soft',
  success: 'border-success-soft',
  info: 'border-info-soft',
};

const TITLES: Record<AlertVariant, string> = {
  error: 'text-danger-soft',
  warning: 'text-warning-soft',
  success: 'text-success-soft',
  info: 'text-info-soft',
};

/**
 * Message for the user. Errors use `role="alert"` (announced at once by screen readers), the
 * other variants `role="status"`. The meaning is in the title too, not only in the color.
 */
@Component({
  selector: 'ui-alert',
  host: {
    '[class]': 'classes()',
    '[attr.role]': "variant() === 'error' ? 'alert' : 'status'",
  },
  template: `
    @if (title()) {
      <p class="font-semibold" [class]="titleClass()">{{ title() }}</p>
    }
    <div class="text-fg"><ng-content /></div>
  `,
})
export class Alert {
  readonly variant = input<AlertVariant>('info');
  readonly title = input<string>();

  protected readonly classes = computed(
    () => `block rounded-lg border-l-4 bg-surface-muted px-3 py-2.5 ${BORDERS[this.variant()]}`,
  );
  protected readonly titleClass = computed(() => TITLES[this.variant()]);
}
