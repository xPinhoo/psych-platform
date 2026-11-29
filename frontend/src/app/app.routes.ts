import { Routes } from '@angular/router';
import { roleGuard } from './core/auth/role.guard';

export const routes: Routes = [
  // ---- Public ----
  {
    path: '',
    loadComponent: () =>
      import('./features/psychologists/psychologist-list').then((m) => m.PsychologistList),
  },
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login').then((m) => m.Login),
  },
  {
    path: 'register',
    loadComponent: () => import('./features/auth/register').then((m) => m.Register),
  },

  // ---- One area per role. The guard on the parent protects every child page added later. ----
  {
    path: 'psychologist',
    canActivate: [roleGuard('PSYCHOLOGIST')],
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./features/psychologist-area/psychologist-home').then((m) => m.PsychologistHome),
      },
    ],
  },
  {
    path: 'patient',
    canActivate: [roleGuard('PATIENT')],
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./features/patient-area/patient-home').then((m) => m.PatientHome),
      },
    ],
  },
  {
    path: 'admin',
    canActivate: [roleGuard('ADMIN')],
    children: [
      {
        path: '',
        loadComponent: () => import('./features/admin-area/admin-home').then((m) => m.AdminHome),
      },
    ],
  },

  { path: '**', redirectTo: '' },
];
