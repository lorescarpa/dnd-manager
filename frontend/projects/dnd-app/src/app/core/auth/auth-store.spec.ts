import { TestBed } from '@angular/core/testing';
import { AuthStore, TOKEN_STORAGE_KEY } from './auth-store';
import { USER, http, provideTestApp, settle } from '../../testing/test-helpers';

describe('AuthStore', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: provideTestApp() });
  });

  afterEach(() => http().verify());

  it('starts without a session', () => {
    const store = TestBed.inject(AuthStore);

    expect(store.token()).toBeNull();
    expect(store.isAuthenticated()).toBe(false);
  });

  it('restores the token saved in sessionStorage', () => {
    sessionStorage.setItem(TOKEN_STORAGE_KEY, 'saved-token');

    expect(TestBed.inject(AuthStore).isAuthenticated()).toBe(true);
  });

  it('logs in, saves the token and loads the profile with it', async () => {
    const store = TestBed.inject(AuthStore);

    const login = store.login('giulia@example.com', 'segreta123');
    const request = http().expectOne('/api/auth/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ email: 'giulia@example.com', password: 'segreta123' });
    request.flush({ accessToken: 'new-token', tokenType: 'Bearer' });
    await settle();
    const me = http().expectOne('/api/users/me');
    expect(me.request.headers.get('Authorization')).toBe('Bearer new-token');
    me.flush(USER);
    await login;

    expect(store.token()).toBe('new-token');
    expect(store.user()).toEqual(USER);
    expect(sessionStorage.getItem(TOKEN_STORAGE_KEY)).toBe('new-token');
  });

  it('keeps no session when the login fails', async () => {
    const store = TestBed.inject(AuthStore);

    const login = store.login('giulia@example.com', 'sbagliata');
    http()
      .expectOne('/api/auth/login')
      .flush({ title: 'Unauthorized', status: 401 }, { status: 401, statusText: 'Unauthorized' });

    await expect(login).rejects.toMatchObject({ status: 401 });
    expect(store.isAuthenticated()).toBe(false);
    expect(sessionStorage.getItem(TOKEN_STORAGE_KEY)).toBeNull();
  });

  it('logs out and forgets the token', () => {
    sessionStorage.setItem(TOKEN_STORAGE_KEY, 'saved-token');
    const store = TestBed.inject(AuthStore);

    store.logout();

    expect(store.isAuthenticated()).toBe(false);
    expect(store.user()).toBeNull();
    expect(sessionStorage.getItem(TOKEN_STORAGE_KEY)).toBeNull();
  });
});
