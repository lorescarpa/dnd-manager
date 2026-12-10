import { Component, input } from '@angular/core';
import { NgIcon } from '@ng-icons/core';

/**
 * SVG icon from @ng-icons (Lucide for the interface, Game-icons for the game content), passed as
 * the imported constant, e.g. `[svg]="lucideTrash2"`: only the icons used end up in the bundle.
 * Decorative by default (hidden to screen readers); with `label` it is an image with that name.
 * The color is the text color; the size follows the font size unless `size` is set.
 */
@Component({
  selector: 'ui-icon',
  imports: [NgIcon],
  host: {
    class: 'inline-flex shrink-0 items-center',
    '[attr.role]': "label() ? 'img' : null",
    '[attr.aria-label]': 'label() || null',
    '[attr.aria-hidden]': "label() ? null : 'true'",
  },
  template: `<ng-icon [svg]="svg()" [size]="size()" />`,
})
export class Icon {
  readonly svg = input.required<string>();
  readonly label = input<string>();
  readonly size = input('1.25em');
}
