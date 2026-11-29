import { Role } from './auth.models';

/** Where each role "lives" in the app. Used after login and when someone opens another role's page. */
export function homeFor(role: Role): string {
  switch (role) {
    case 'PSYCHOLOGIST':
      return '/psychologist';
    case 'PATIENT':
      return '/patient';
    case 'ADMIN':
      return '/admin';
  }
}
