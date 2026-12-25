import { Routes } from '@angular/router';

export default [
  {
    path: '',
    title: 'Traitement du sinistre',
    loadComponent: () => import('./workflow-page').then((m) => m.WorkflowPage),
  },
] satisfies Routes;
