import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Fieldset } from './fieldset';

@Component({
  imports: [Fieldset],
  template: `
    <ui-fieldset legend="Caratteristiche" description="Punteggi da 1 a 20.">
      <input aria-label="Forza" />
    </ui-fieldset>
  `,
})
class Host {}

describe('Fieldset', () => {
  it('names the group with the legend and projects the fields', async () => {
    const fixture = TestBed.createComponent(Host);
    await fixture.whenStable();
    const fieldset = (fixture.nativeElement as HTMLElement).querySelector('fieldset')!;

    expect(fieldset.querySelector('legend')?.textContent?.trim()).toBe('Caratteristiche');
    expect(fieldset.textContent).toContain('Punteggi da 1 a 20.');
    expect(fieldset.querySelector('input[aria-label="Forza"]')).not.toBeNull();
  });
});
