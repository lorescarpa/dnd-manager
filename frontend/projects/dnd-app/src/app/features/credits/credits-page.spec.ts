import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { CreditsPage } from './credits-page';

describe('CreditsPage', () => {
  function render(): HTMLElement {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(CreditsPage);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  it('credits the SRD, the icons and the fonts', () => {
    const text = render().textContent ?? '';

    expect(text).toContain('System Reference Document 5.1');
    expect(text).toContain('Creative Commons Attribution 4.0');
    expect(text).toContain('game-icons.net');
    expect(text).toContain('CC BY 3.0');
    expect(text).toContain('Lucide');
    expect(text).toContain('SIL Open Font License');
  });

  it('links each license', () => {
    const hrefs = [...render().querySelectorAll('a')].map((a) => a.getAttribute('href'));

    expect(hrefs).toContain('https://creativecommons.org/licenses/by/4.0/legalcode');
    expect(hrefs).toContain('https://creativecommons.org/licenses/by/3.0/');
  });
});
