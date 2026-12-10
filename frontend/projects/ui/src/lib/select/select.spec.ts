import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { FormField, form, required } from '@angular/forms/signals';
import { Select } from './select';

@Component({
  imports: [Select, FormField],
  template: `
    <ui-select
      label="Classe"
      placeholder="Scegli la classe"
      [options]="options"
      [formField]="sheet.characterClass"
    />
  `,
})
class Host {
  readonly options = [
    { value: 'FIGHTER', label: 'Guerriero' },
    { value: 'WIZARD', label: 'Mago' },
  ];
  readonly model = signal({ characterClass: 'WIZARD' });
  readonly sheet = form(this.model, (path) => {
    required(path.characterClass, { message: 'Scegli la classe.' });
  });
}

async function render() {
  const fixture = TestBed.createComponent(Host);
  await fixture.whenStable();
  const element = fixture.nativeElement as HTMLElement;
  const select = element.querySelector('select')!;
  return { fixture, element, select };
}

describe('Select', () => {
  it('lists the placeholder and the options, with the value selected', async () => {
    const { element, select } = await render();
    const options = [...select.options].map((option) => option.textContent?.trim());

    expect(options).toEqual(['Scegli la classe', 'Guerriero', 'Mago']);
    expect(select.value).toBe('WIZARD');
    expect(select.required).toBe(true);
    expect(element.querySelector('label')!.htmlFor).toBe(select.id);
  });

  it('writes the chosen value', async () => {
    const { fixture, select } = await render();

    select.value = 'FIGHTER';
    select.dispatchEvent(new Event('change'));
    await fixture.whenStable();

    expect(fixture.componentInstance.model().characterClass).toBe('FIGHTER');
  });

  it('shows the errors once touched', async () => {
    const { fixture, element, select } = await render();

    select.value = '';
    select.dispatchEvent(new Event('change'));
    select.dispatchEvent(new Event('blur'));
    await fixture.whenStable();

    expect(select.getAttribute('aria-invalid')).toBe('true');
    expect(element.querySelector('ul')?.textContent).toContain('Scegli la classe.');
  });
});
