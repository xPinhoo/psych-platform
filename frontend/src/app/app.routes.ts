import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  // Public area: anyone (including new patients) can see the clinic's team.
  {
    path: '',
    loadComponent: () =>
      import('./features/psychologists/psychologist-list').then((m) => m.PsychologistList),
  },
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login').then((m) => m.Login),
  },
  // Logged-in area.
  {
    path: 'account',
    canActivate: [authGuard],
    loadComponent: () => import('./features/account/account').then((m) => m.Account),
  },
  { path: '**', redirectTo: '' },
];
