import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { FormField, form, max, min, required } from '@angular/forms/signals';
import { NumberField } from './number-field';

@Component({
  imports: [NumberField, FormField],
  template: `<ui-number-field label="Livello" hint="Da 1 a 20." [formField]="sheet.level" />`,
})
class Host {
  readonly model = signal<{ level: number | null }>({ level: 3 });
  readonly sheet = form(this.model, (path) => {
    required(path.level, { message: 'Inserisci il livello.' });
    min(path.level, 1, { message: 'Almeno 1.' });
    max(path.level, 20, { message: 'Al massimo 20.' });
  });
}

async function render() {
  const fixture = TestBed.createComponent(Host);
  await fixture.whenStable();
  const element = fixture.nativeElement as HTMLElement;
  const input = element.querySelector('input')!;
  const type = async (value: string) => {
    input.value = value;
    input.dispatchEvent(new Event('input'));
    input.dispatchEvent(new Event('blur'));
    await fixture.whenStable();
  };
  return { fixture, element, input, type };
}

describe('NumberField', () => {
  it('shows the value and links the label and the hint', async () => {
    const { element, input } = await render();

    expect(input.getAttribute('role')).toBe('spinbutton');
    expect(input.value).toBe('3');
    expect(element.querySelector('label')!.htmlFor).toBe(input.id);
    expect(input.getAttribute('aria-describedby')).toBe(element.querySelector('p')!.id);
  });

  it('gets min, max and required from the schema', async () => {
    const { input } = await render();

    expect(input.getAttribute('aria-valuemin')).toBe('1');
    expect(input.getAttribute('aria-valuemax')).toBe('20');
    expect(input.required).toBe(true);
  });

  it('writes a number, and null when empty', async () => {
    const { fixture, type } = await render();

    await type('12');
    expect(fixture.componentInstance.model().level).toBe(12);

    await type('');
    expect(fixture.componentInstance.model().level).toBeNull();
  });

  it('keeps the value within min and max', async () => {
    const { fixture, input, type } = await render();

    await type('25');

    expect(fixture.componentInstance.model().level).toBe(20);
    expect(input.value).toBe('20');
  });

  it('shows the errors once touched', async () => {
    const { element, input, type } = await render();

    await type('');

    expect(input.getAttribute('aria-invalid')).toBe('true');
    expect(element.querySelector('ul')?.textContent).toContain('Inserisci il livello.');
    expect(input.getAttribute('aria-describedby')).toContain(element.querySelector('ul')!.id);
  });
});
