import { Component, booleanAttribute, computed, input } from '@angular/core';

export type ButtonVariant = 'primary' | 'secondary' | 'accent' | 'danger' | 'ghost';

const BASE =
  'inline-flex min-h-11 cursor-pointer items-center justify-center gap-2 rounded-lg border px-4 ' +
  'font-semibold transition-colors duration-150 focus-visible:outline-2 focus-visible:outline-offset-2 ' +
  'focus-visible:outline-ring disabled:cursor-not-allowed disabled:opacity-50';

// Literal class strings, so that Tailwind finds them when it scans the sources.
const VARIANTS: Record<ButtonVariant, string> = {
  primary: 'border-transparent bg-primary text-on-primary hover:not-disabled:bg-primary-hover',
  secondary: 'border-input-border bg-transparent text-fg hover:not-disabled:bg-surface-muted',
  accent: 'border-transparent bg-accent text-on-accent hover:not-disabled:bg-accent-hover',
  danger: 'border-transparent bg-danger text-on-danger hover:not-disabled:bg-danger-hover',
  ghost: 'border-transparent bg-transparent text-fg hover:not-disabled:bg-surface-muted',
};

/**
 * Style of a native button or link: the host keeps its semantics (keyboard, `type`, `disabled`,
 * `href`). With `loading` it shows a spinner and sets `aria-busy`; disabling it is up to the
 * consumer, to avoid double submits.
 */
@Component({
  selector: 'button[uiButton], a[uiButton]',
  host: {
    '[class]': 'classes()',
    '[attr.aria-busy]': 'loading() || null',
  },
  template: `
    @if (loading()) {
      <svg
        class="size-4 motion-safe:animate-spin"
        viewBox="0 0 24 24"
        fill="none"
        aria-hidden="true"
      >
        <circle cx="12" cy="12" r="9" stroke="currentColor" stroke-opacity="0.3" stroke-width="3" />
        <path
          d="M21 12a9 9 0 0 0-9-9"
          stroke="currentColor"
          stroke-width="3"
          stroke-linecap="round"
        />
      </svg>
    }
    <ng-content />
  `,
})
export class Button {
  readonly variant = input<ButtonVariant>('primary');
  readonly loading = input(false, { transform: booleanAttribute });

  protected readonly classes = computed(() => `${BASE} ${VARIANTS[this.variant()]}`);
}
