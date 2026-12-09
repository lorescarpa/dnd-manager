import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { Shell } from './shell';
import { AuthStore, TOKEN_STORAGE_KEY } from '../core/auth/auth-store';
import { USER, http, provideTestApp, settle } from '../testing/test-helpers';

describe('Shell', () => {
  beforeEach(() => {
    sessionStorage.clear();
    sessionStorage.setItem(TOKEN_STORAGE_KEY, 'token-1');
    TestBed.configureTestingModule({ providers: provideTestApp() });
  });

  afterEach(() => http().verify());

  async function render() {
    const fixture = TestBed.createComponent(Shell);
    http().expectOne('/api/users/me').flush(USER);
    await settle();
    await fixture.whenStable();
    return { fixture, shell: fixture.nativeElement as HTMLElement };
  }

  it('loads and shows the name of the user', async () => {
    const { shell } = await render();

    expect(shell.querySelector('header')?.textContent).toContain('Giulia');
  });

  it('has a skip link to the main content', async () => {
    const { shell } = await render();
    const skip = shell.querySelector('a[href="#main"]');

    expect(skip?.textContent).toContain('Vai al contenuto');
    expect(shell.querySelector('main#main')).not.toBeNull();
  });

  it('logs out and opens the login', async () => {
    const { shell } = await render();
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate');

    const logout = Array.from(shell.querySelectorAll('button')).find((button) =>
      button.textContent?.includes('Esci'),
    );
    logout!.click();

    expect(TestBed.inject(AuthStore).isAuthenticated()).toBe(false);
    expect(navigate).toHaveBeenCalledWith(['/login']);
  });
});
