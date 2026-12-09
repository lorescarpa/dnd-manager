import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { FormField, form, minLength, required } from '@angular/forms/signals';
import { TextField } from './text-field';

@Component({
  imports: [TextField, FormField],
  template: `
    <ui-text-field
      label="Password"
      type="password"
      hint="Almeno 8 caratteri."
      [formField]="login.password"
    />
  `,
})
class Host {
  readonly model = signal({ password: '' });
  readonly login = form(this.model, (path) => {
    required(path.password, { message: 'Inserisci la password.' });
    minLength(path.password, 8, { message: 'Almeno 8 caratteri.' });
  });
}

async function render() {
  const fixture = TestBed.createComponent(Host);
  await fixture.whenStable();
  const element = fixture.nativeElement as HTMLElement;
  const input = element.querySelector('input')!;
  return { fixture, element, input };
}

async function type(
  fixture: { whenStable(): Promise<unknown> },
  input: HTMLInputElement,
  value: string,
) {
  input.value = value;
  input.dispatchEvent(new Event('input'));
  await fixture.whenStable();
}

describe('TextField', () => {
  it('links the label and the hint to the input', async () => {
    const { element, input } = await render();
    const label = element.querySelector('label')!;
    const hint = element.querySelector('p')!;

    expect(label.htmlFor).toBe(input.id);
    expect(label.textContent).toContain('Password');
    expect(input.type).toBe('password');
    expect(input.getAttribute('aria-describedby')).toBe(hint.id);
  });

  it('gets required from the form schema', async () => {
    const { element, input } = await render();

    expect(input.required).toBe(true);
    expect(element.querySelector('label span')?.getAttribute('aria-hidden')).toBe('true');
  });

  it('writes the typed value into the form model', async () => {
    const { fixture, input } = await render();

    await type(fixture, input, 'segreta123');

    expect(fixture.componentInstance.model().password).toBe('segreta123');
  });

  it('shows the errors only after the field is touched', async () => {
    const { fixture, element, input } = await render();
    await type(fixture, input, 'abc');
    expect(element.querySelector('ul')).toBeNull();
    expect(input.hasAttribute('aria-invalid')).toBe(false);

    input.dispatchEvent(new Event('blur'));
    await fixture.whenStable();

    const errors = element.querySelector('ul')!;
    expect(errors.textContent).toContain('Almeno 8 caratteri.');
    expect(input.getAttribute('aria-invalid')).toBe('true');
    expect(input.getAttribute('aria-describedby')).toContain(errors.id);
    expect(fixture.componentInstance.login.password().touched()).toBe(true);
  });

  it('hides the errors when the value becomes valid', async () => {
    const { fixture, element, input } = await render();
    input.dispatchEvent(new Event('blur'));
    await fixture.whenStable();
    expect(element.querySelector('ul')?.textContent).toContain('Inserisci la password.');

    await type(fixture, input, 'segreta123');

    expect(element.querySelector('ul')).toBeNull();
    expect(input.hasAttribute('aria-invalid')).toBe(false);
  });
});
