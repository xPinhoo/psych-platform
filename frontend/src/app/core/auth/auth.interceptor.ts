import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/**
 * Runs for every HttpClient request:
 * 1. Adds "Authorization: Bearer <token>" to calls to OUR api (never to third-party URLs,
 *    or we'd leak the token).
 * 2. If the API answers 401 to a request that carried a token, the token is no longer valid
 *    (expired, or the server secret changed): log out and send the user to /login.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const token = auth.token();
  const isOurApi = req.url.startsWith('/api/');
  const request = token && isOurApi
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(request).pipe(
    catchError((error: unknown) => {
      // Without a token, a 401 is just "wrong password" on the login form: let the form handle it.
      if (error instanceof HttpErrorResponse && error.status === 401 && request.headers.has('Authorization')) {
        auth.logout();
        router.navigate(['/login'], { queryParams: { returnUrl: router.url } });
      }
      return throwError(() => error);
    }),
  );
};
