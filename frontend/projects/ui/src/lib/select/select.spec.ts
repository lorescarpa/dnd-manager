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
    <ui-select
      label="Sottoclasse"
      placeholder="Nessuna"
      [options]="options"
      [formField]="sheet.subclass"
    />
  `,
})
class Host {
  readonly options = [
    { value: 'FIGHTER', label: 'Guerriero' },
    { value: 'WIZARD', label: 'Mago' },
  ];
  readonly model = signal({ characterClass: 'WIZARD', subclass: '' });
  readonly sheet = form(this.model, (path) => {
    required(path.characterClass, { message: 'Scegli la classe.' });
  });
}

async function render() {
  const fixture = TestBed.createComponent(Host);
  await fixture.whenStable();
  const element = fixture.nativeElement as HTMLElement;
  const [characterClass, subclass] = Array.from(
    element.querySelectorAll<HTMLElement>('[role="combobox"]'),
  );
  const open = async (trigger: HTMLElement) => {
    trigger.click();
    // The portal opens asynchronously (overlay and positioning).
    for (let i = 0; i < 5; i++) {
      await new Promise((resolve) => setTimeout(resolve));
      await fixture.whenStable();
    }
    return Array.from(document.querySelectorAll<HTMLElement>('[role="option"]'));
  };
  return { fixture, element, characterClass, subclass, open };
}

describe('Select', () => {
  afterEach(() => document.querySelectorAll('[role="listbox"]').forEach((list) => list.remove()));

  it('labels the combobox and shows the chosen option', async () => {
    const { element, characterClass } = await render();
    const label = element.querySelector('label')!;

    expect(characterClass.getAttribute('aria-labelledby')).toBe(label.id);
    expect(characterClass.getAttribute('aria-required')).toBe('true');
    expect(characterClass.textContent).toContain('Mago');
  });

  it('shows the placeholder while there is no choice', async () => {
    const { subclass } = await render();

    expect(subclass.textContent).toContain('Nessuna');
    expect(subclass.getAttribute('aria-required')).toBeNull();
  });

  it('lists the options, with the empty choice only when optional', async () => {
    const { characterClass, subclass, open } = await render();

    const required = await open(characterClass);
    expect(required.map((option) => option.textContent?.trim())).toEqual(['Guerriero', 'Mago']);
    expect(characterClass.getAttribute('aria-expanded')).toBe('true');
    required[0].click();

    const optional = await open(subclass);
    expect(optional.map((option) => option.textContent?.trim())).toEqual([
      'Nessuna',
      'Guerriero',
      'Mago',
    ]);
  });

  it('writes the chosen value', async () => {
    const { fixture, characterClass, open } = await render();

    const options = await open(characterClass);
    options[0].click();
    await fixture.whenStable();

    expect(fixture.componentInstance.model().characterClass).toBe('FIGHTER');
    expect(characterClass.textContent).toContain('Guerriero');
  });

  it('shows the errors once touched', async () => {
    const { fixture, element, characterClass } = await render();

    fixture.componentInstance.model.update((model) => ({ ...model, characterClass: '' }));
    characterClass.dispatchEvent(new Event('blur'));
    await fixture.whenStable();

    expect(characterClass.getAttribute('aria-invalid')).toBe('true');
    expect(element.querySelector('ul')?.textContent).toContain('Scegli la classe.');
  });
});
