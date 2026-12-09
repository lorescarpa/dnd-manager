import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { TOKEN_STORAGE_KEY } from './auth-store';
import { authGuard, guestGuard, safeReturnUrl } from './auth.guards';
import { Blank } from '../../testing/test-helpers';
import { provideRouter } from '@angular/router';

describe('auth guards', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: 'login', canMatch: [guestGuard], component: Blank },
          { path: 'characters/:id', canMatch: [authGuard], component: Blank },
          { path: '', canMatch: [authGuard], component: Blank },
        ]),
      ],
    });
  });

  async function navigate(url: string): Promise<string> {
    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl(url);
    return TestBed.inject(Router).url;
  }

  it('sends a visitor to the login, remembering the page', async () => {
    expect(await navigate('/characters/42')).toBe('/login?returnUrl=%2Fcharacters%2F42');
  });

  it('sends a visitor of the home page to the login without returnUrl', async () => {
    expect(await navigate('/')).toBe('/login');
  });

  it('lets an authenticated user in', async () => {
    sessionStorage.setItem(TOKEN_STORAGE_KEY, 'token');

    expect(await navigate('/characters/42')).toBe('/characters/42');
  });

  it('sends an authenticated user away from the login', async () => {
    sessionStorage.setItem(TOKEN_STORAGE_KEY, 'token');

    expect(await navigate('/login')).toBe('/');
  });
});

describe('safeReturnUrl', () => {
  it('keeps the paths of the app', () => {
    expect(safeReturnUrl('/characters/42?tab=spells')).toBe('/characters/42?tab=spells');
  });

  it.each([
    undefined,
    null,
    '',
    'https://evil.example',
    '//evil.example',
    '/\\evil.example',
    'javascript:alert(1)',
  ])('replaces %s with the home page', (value) => {
    expect(safeReturnUrl(value)).toBe('/');
  });
});
