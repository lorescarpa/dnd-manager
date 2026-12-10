import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { FormField, form, validate } from '@angular/forms/signals';
import { Checkbox } from './checkbox';

@Component({
  imports: [Checkbox, FormField],
  template: `<ui-checkbox label="Scudo" [formField]="sheet.shield" />`,
})
class Host {
  readonly model = signal({ shield: false });
  readonly sheet = form(this.model, (path) => {
    validate(path.shield, ({ value }) =>
      value() ? { kind: 'noShield', message: 'Niente scudo con questa classe.' } : undefined,
    );
  });
}

async function render() {
  const fixture = TestBed.createComponent(Host);
  await fixture.whenStable();
  const element = fixture.nativeElement as HTMLElement;
  const input = element.querySelector<HTMLButtonElement>('[role="checkbox"]')!;
  return { fixture, element, input };
}

describe('Checkbox', () => {
  it('wraps the checkbox in its label', async () => {
    const { element, input } = await render();

    expect(input.getAttribute('aria-checked')).toBe('false');
    expect(element.querySelector('label')!.htmlFor).toBe(input.id);
    expect(element.querySelector('label')!.textContent).toContain('Scudo');
  });

  it('writes the checked state and shows the errors', async () => {
    const { fixture, element, input } = await render();

    input.click();
    input.dispatchEvent(new Event('blur'));
    await fixture.whenStable();

    expect(fixture.componentInstance.model().shield).toBe(true);
    expect(input.getAttribute('aria-checked')).toBe('true');
    expect(input.getAttribute('aria-invalid')).toBe('true');
    expect(element.querySelector('ul')?.textContent).toContain('Niente scudo');
  });
});
