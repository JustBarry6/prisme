import { Routes } from '@angular/router';

export default [
  { path: '', pathMatch: 'full', redirectTo: 'users' },
  {
    path: 'users',
    title: 'Utilisateurs',
    loadComponent: () => import('./user-directory').then((m) => m.UserDirectory),
  },
] satisfies Routes;
