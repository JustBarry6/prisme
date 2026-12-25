import { Routes } from '@angular/router';

export default [
  {
    path: '',
    title: 'Documents',
    loadComponent: () => import('./documents-page').then((m) => m.DocumentsPage),
  },
] satisfies Routes;
