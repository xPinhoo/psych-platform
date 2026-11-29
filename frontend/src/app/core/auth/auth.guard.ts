import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

/**
 * Blocks routes for logged-out users and sends them to /login, remembering where they were going.
 *
 * Guards are for UX only: they hide pages, they don't protect data. The API's own checks
 * (401/403) are the real security, because anyone can edit the JavaScript in their browser.
 */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (auth.isLoggedIn()) {
    return true;
  }
  // Returning a UrlTree (instead of calling navigate) lets the router cancel and redirect in one step.
  return router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
};
