import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Badge, BadgeVariant } from './badge';

@Component({ imports: [Badge], template: `<ui-badge [variant]="variant()">In campagna</ui-badge>` })
class Host {
  readonly variant = signal<BadgeVariant>('neutral');
}

describe('Badge', () => {
  it('shows the text with the colors of the variant', async () => {
    const fixture = TestBed.createComponent(Host);
    await fixture.whenStable();
    const badge = (fixture.nativeElement as HTMLElement).querySelector('ui-badge')!;
    expect(badge.textContent).toBe('In campagna');
    expect(badge.classList).toContain('text-fg-muted');

    fixture.componentInstance.variant.set('magic');
    await fixture.whenStable();

    expect(badge.classList).toContain('text-magic-soft');
    expect(badge.classList).not.toContain('text-fg-muted');
  });
});
