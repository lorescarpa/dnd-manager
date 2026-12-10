import { Component } from '@angular/core';

/** Panel on the surface color. The content decides its own layout. */
@Component({
  selector: 'ui-card',
  host: { class: 'block rounded-lg border border-divider bg-surface p-4 sm:p-5' },
  template: `<ng-content />`,
})
export class Card {}
