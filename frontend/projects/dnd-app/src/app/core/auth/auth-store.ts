import { computed, inject } from '@angular/core';
import { patchState, signalStore, withComputed, withMethods, withState } from '@ngrx/signals';
import { firstValueFrom } from 'rxjs';
import { AuthService, User, UsersService } from '../../api';

/** The JWT lives in sessionStorage: it survives a reload and goes away when the tab is closed. */
export const TOKEN_STORAGE_KEY = 'dnd.accessToken';

interface AuthState {
  token: string | null;
  user: User | null;
}

/**
 * Session of the current user. The profile is loaded by the shell (`loadUser`), not when the
 * store is created: the request goes through the auth interceptor, which injects this store.
 */
export const AuthStore = signalStore(
  { providedIn: 'root' },
  withState<AuthState>(() => ({ token: sessionStorage.getItem(TOKEN_STORAGE_KEY), user: null })),
  withComputed(({ token }) => ({
    isAuthenticated: computed(() => token() !== null),
  })),
  withMethods((store, auth = inject(AuthService), users = inject(UsersService)) => {
    async function loadUser(): Promise<void> {
      patchState(store, { user: await firstValueFrom(users.getCurrentUser()) });
    }

    return {
      async login(email: string, password: string): Promise<void> {
        const response = await firstValueFrom(auth.login({ loginRequest: { email, password } }));
        sessionStorage.setItem(TOKEN_STORAGE_KEY, response.accessToken);
        patchState(store, { token: response.accessToken, user: null });
        await loadUser();
      },
      loadUser,
      logout(): void {
        sessionStorage.removeItem(TOKEN_STORAGE_KEY);
        patchState(store, { token: null, user: null });
      },
    };
  }),
);
