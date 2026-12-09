import { Component, computed, input } from '@angular/core';

export type BadgeVariant =
  'neutral' | 'primary' | 'success' | 'warning' | 'danger' | 'info' | 'magic';

// Pastel text on a background of the same color at 15%. Literal strings for the Tailwind scan.
const VARIANTS: Record<BadgeVariant, string> = {
  neutral: 'bg-fg-muted/15 text-fg-muted',
  primary: 'bg-primary-soft/15 text-primary-soft',
  success: 'bg-success-soft/15 text-success-soft',
  warning: 'bg-warning-soft/15 text-warning-soft',
  danger: 'bg-danger-soft/15 text-danger-soft',
  info: 'bg-info-soft/15 text-info-soft',
  magic: 'bg-magic-soft/15 text-magic-soft',
};

/** Short state label (condition, campaign, level…). The text carries the meaning, not the color. */
@Component({
  selector: 'ui-badge',
  host: { '[class]': 'classes()' },
  template: `<ng-content />`,
})
export class Badge {
  readonly variant = input<BadgeVariant>('neutral');

  protected readonly classes = computed(
    () =>
      `inline-flex items-center gap-1 whitespace-nowrap rounded-full px-2 py-0.5 text-sm font-semibold ${VARIANTS[this.variant()]}`,
  );
}
