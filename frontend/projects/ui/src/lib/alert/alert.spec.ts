import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Alert, AlertVariant } from './alert';

@Component({
  imports: [Alert],
  template: `<ui-alert [variant]="variant()" [title]="title()"
    >Email o password non validi.</ui-alert
  >`,
})
class Host {
  readonly variant = signal<AlertVariant>('error');
  readonly title = signal<string | undefined>('Accesso non riuscito');
}

async function render() {
  const fixture = TestBed.createComponent(Host);
  await fixture.whenStable();
  const alert = (fixture.nativeElement as HTMLElement).querySelector('ui-alert')!;
  return { fixture, alert };
}

describe('Alert', () => {
  it('announces errors at once with role alert', async () => {
    const { alert } = await render();

    expect(alert.getAttribute('role')).toBe('alert');
    expect(alert.textContent).toContain('Accesso non riuscito');
    expect(alert.textContent).toContain('Email o password non validi.');
  });

  it('uses role status for the other variants', async () => {
    const { fixture, alert } = await render();

    fixture.componentInstance.variant.set('success');
    await fixture.whenStable();

    expect(alert.getAttribute('role')).toBe('status');
    expect(alert.classList).toContain('border-success-soft');
  });

  it('shows no title when it is missing', async () => {
    const { fixture, alert } = await render();

    fixture.componentInstance.title.set(undefined);
    await fixture.whenStable();

    expect(alert.querySelector('p')).toBeNull();
  });
});
