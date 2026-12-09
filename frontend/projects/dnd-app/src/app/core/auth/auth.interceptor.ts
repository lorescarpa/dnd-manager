import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { API_BASE_PATH } from '../http/api-base-path';
import { AuthStore } from './auth-store';

/**
 * Adds the token to the API requests only, so that it never reaches other hosts. A 401 on a
 * request sent with a token means the session expired: logout and back to the login page.
 */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const store = inject(AuthStore);
  const router = inject(Router);
  const token = store.token();
  const withToken = token !== null && request.url.startsWith(`${API_BASE_PATH}/`);

  const sent = withToken
    ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : request;
  return next(sent).pipe(
    catchError((error: unknown) => {
      if (withToken && error instanceof HttpErrorResponse && error.status === 401) {
        store.logout();
        void router.navigate(['/login'], { queryParams: { expired: true } });
      }
      return throwError(() => error);
    }),
  );
};
