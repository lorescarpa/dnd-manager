import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { gameDiceTwentyFacesTwenty } from '@ng-icons/game-icons';
import { lucideTrash2 } from '@ng-icons/lucide';
import { Icon } from './icon';

@Component({
  imports: [Icon],
  template: `<ui-icon [svg]="svg()" [label]="label()" />`,
})
class Host {
  readonly svg = signal(lucideTrash2);
  readonly label = signal<string | undefined>(undefined);
}

async function render() {
  const fixture = TestBed.createComponent(Host);
  await fixture.whenStable();
  const icon = (fixture.nativeElement as HTMLElement).querySelector('ui-icon')!;
  return { fixture, icon };
}

describe('Icon', () => {
  it('draws the svg it receives', async () => {
    const { fixture, icon } = await render();
    expect(icon.querySelector('svg')).not.toBeNull();

    fixture.componentInstance.svg.set(gameDiceTwentyFacesTwenty);
    await fixture.whenStable();

    expect(icon.querySelector('svg')?.getAttribute('fill')).toBe('currentColor');
  });

  it('is hidden to screen readers when decorative', async () => {
    const { icon } = await render();

    expect(icon.getAttribute('aria-hidden')).toBe('true');
    expect(icon.hasAttribute('role')).toBe(false);
  });

  it('is an image named by the label when it carries meaning', async () => {
    const { fixture, icon } = await render();

    fixture.componentInstance.label.set('Elimina');
    await fixture.whenStable();

    expect(icon.getAttribute('role')).toBe('img');
    expect(icon.getAttribute('aria-label')).toBe('Elimina');
    expect(icon.hasAttribute('aria-hidden')).toBe(false);
  });
});
