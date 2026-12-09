import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Card } from './card';

@Component({ imports: [Card], template: `<ui-card><h2>Thorin</h2></ui-card>` })
class Host {}

describe('Card', () => {
  it('shows its content on the surface color', async () => {
    const fixture = TestBed.createComponent(Host);
    await fixture.whenStable();
    const card = (fixture.nativeElement as HTMLElement).querySelector('ui-card')!;

    expect(card.querySelector('h2')?.textContent).toBe('Thorin');
    expect(card.classList).toContain('bg-surface');
  });
});
