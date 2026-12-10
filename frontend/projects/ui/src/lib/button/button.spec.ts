import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Button, ButtonVariant } from './button';

@Component({
  imports: [Button],
  template: `<button uiButton type="submit" [variant]="variant()" [loading]="loading()">
    Salva
  </button>`,
})
class Host {
  readonly variant = signal<ButtonVariant>('primary');
  readonly loading = signal(false);
}

async function render() {
  const fixture = TestBed.createComponent(Host);
  await fixture.whenStable();
  const button = (fixture.nativeElement as HTMLElement).querySelector('button')!;
  return { fixture, button };
}

describe('Button', () => {
  it('keeps the native button and its content', async () => {
    const { button } = await render();

    expect(button.type).toBe('submit');
    expect(button.textContent?.trim()).toBe('Salva');
  });

  it('applies the classes of the variant', async () => {
    const { fixture, button } = await render();
    expect(button.classList).toContain('bg-primary');

    fixture.componentInstance.variant.set('danger');
    await fixture.whenStable();

    expect(button.classList).toContain('bg-danger');
    expect(button.classList).not.toContain('bg-primary');
  });

  it('shows a hidden spinner and sets aria-busy while loading', async () => {
    const { fixture, button } = await render();
    expect(button.hasAttribute('aria-busy')).toBe(false);
    expect(button.querySelector('svg')).toBeNull();

    fixture.componentInstance.loading.set(true);
    await fixture.whenStable();

    expect(button.getAttribute('aria-busy')).toBe('true');
    expect(button.querySelector('ui-icon')?.getAttribute('aria-hidden')).toBe('true');
  });
});
