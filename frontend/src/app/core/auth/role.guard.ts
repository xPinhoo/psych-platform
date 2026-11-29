import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Role } from './auth.models';
import { AuthService } from './auth.service';
import { homeFor } from './role-home';

/**
 * Guard factory: roleGuard('PATIENT') returns a guard that only lets patients in.
 *
 * - Logged out      → /login?returnUrl=…   (same as authGuard)
 * - Wrong role      → that user's own area (a patient opening /psychologist lands on /patient)
 *
 * Like every guard this is UX, not security: the API's @PreAuthorize rules are what really
 * stop a patient from reading psychologist data.
 */
export function roleGuard(...allowed: Role[]): CanActivateFn {
  return (_route, state) => {
    const auth = inject(AuthService);
    const router = inject(Router);
    const user = auth.currentUser();

    if (!user) {
      return router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
    }
    if (allowed.includes(user.role)) {
      return true;
    }
    return router.parseUrl(homeFor(user.role));
  };
}
