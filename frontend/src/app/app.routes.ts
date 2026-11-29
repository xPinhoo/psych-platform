import { Routes } from '@angular/router';

export const routes: Routes = [
  // Public area: anyone (including new patients) can see the clinic's team.
  {
    path: '',
    loadComponent: () =>
      import('./features/psychologists/psychologist-list').then((m) => m.PsychologistList),
  },
  { path: '**', redirectTo: '' },
];
