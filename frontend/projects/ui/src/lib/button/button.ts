import { Component, computed, input } from '@angular/core';
import { lucideLoaderCircle } from '@ng-icons/lucide';
import { NgpButton, injectButtonState } from 'ng-primitives/button';
import { Icon } from '../icon/icon';

export type ButtonVariant = 'primary' | 'secondary' | 'accent' | 'danger' | 'ghost';

const BASE =
  'inline-flex min-h-11 cursor-pointer items-center justify-center gap-2 rounded-lg border px-4 ' +
  'font-semibold transition-colors duration-150 data-focus-visible:outline-2 data-focus-visible:outline-offset-2 ' +
  'data-focus-visible:outline-ring data-disabled:cursor-not-allowed data-disabled:opacity-50 ' +
  'data-pending:cursor-wait';

// Literal class strings, so that Tailwind finds them when it scans the sources.
const VARIANTS: Record<ButtonVariant, string> = {
  primary: 'border-transparent bg-primary text-on-primary data-hover:bg-primary-hover',
  secondary: 'border-input-border bg-transparent text-fg data-hover:bg-surface-muted',
  accent: 'border-transparent bg-accent text-on-accent data-hover:bg-accent-hover',
  danger: 'border-transparent bg-danger text-on-danger data-hover:bg-danger-hover',
  ghost: 'border-transparent bg-transparent text-fg data-hover:bg-surface-muted',
};

/**
 * Style of a native button or link on the `ngpButton` primitive: the host keeps its semantics
 * (keyboard, `type`, `href`), the primitive handles `disabled` (also on links, with
 * `aria-disabled`) and sets `data-hover`, `data-press` and `data-focus-visible`; the hover is not
 * applied to touch. With `loading` it shows a spinner, sets `aria-busy` and ignores the clicks.
 */
@Component({
  selector: 'button[uiButton], a[uiButton]',
  imports: [Icon],
  hostDirectives: [{ directive: NgpButton, inputs: ['disabled', 'ngpButtonPending: loading'] }],
  host: {
    '[class]': 'classes()',
    '[attr.aria-busy]': 'state().pending() || null',
  },
  template: `
    @if (state().pending()) {
      <ui-icon class="motion-safe:animate-spin" size="1rem" [svg]="loaderIcon" />
    }
    <ng-content />
  `,
})
export class Button {
  readonly variant = input<ButtonVariant>('primary');
  protected readonly state = injectButtonState();
  protected readonly loaderIcon = lucideLoaderCircle;

  protected readonly classes = computed(() => `${BASE} ${VARIANTS[this.variant()]}`);
}
