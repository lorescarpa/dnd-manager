import { HttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthStore, TOKEN_STORAGE_KEY } from './auth-store';
import { UNAUTHORIZED, http, provideTestApp, settle } from '../../testing/test-helpers';

describe('authInterceptor', () => {
  let client: HttpClient;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: provideTestApp() });
    client = TestBed.inject(HttpClient);
  });

  afterEach(() => http().verify());

  it('adds the token to the API requests', () => {
    sessionStorage.setItem(TOKEN_STORAGE_KEY, 'token-1');

    void firstValueFrom(client.get('/api/characters'));

    expect(http().expectOne('/api/characters').request.headers.get('Authorization')).toBe(
      'Bearer token-1',
    );
  });

  it('never sends the token outside the API', () => {
    sessionStorage.setItem(TOKEN_STORAGE_KEY, 'token-1');

    void firstValueFrom(client.get('https://example.com/api/characters'));

    expect(
      http().expectOne('https://example.com/api/characters').request.headers.has('Authorization'),
    ).toBe(false);
  });

  it('sends no header without a session', () => {
    void firstValueFrom(client.get('/api/srd/weapons'));

    expect(http().expectOne('/api/srd/weapons').request.headers.has('Authorization')).toBe(false);
  });

  it('logs out and opens the login when the token is rejected', async () => {
    sessionStorage.setItem(TOKEN_STORAGE_KEY, 'expired-token');
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate');

    const request = firstValueFrom(client.get('/api/characters'));
    http().expectOne('/api/characters').flush(null, UNAUTHORIZED);

    await expect(request).rejects.toMatchObject({ status: 401 });
    await settle();
    expect(TestBed.inject(AuthStore).isAuthenticated()).toBe(false);
    expect(navigate).toHaveBeenCalledWith(['/login'], { queryParams: { expired: true } });
  });

  it('leaves a 401 without a token to the caller (e.g. wrong credentials)', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate');

    const request = firstValueFrom(client.post('/api/auth/login', {}));
    http().expectOne('/api/auth/login').flush(null, UNAUTHORIZED);

    await expect(request).rejects.toMatchObject({ status: 401 });
    expect(navigate).not.toHaveBeenCalled();
  });
});
