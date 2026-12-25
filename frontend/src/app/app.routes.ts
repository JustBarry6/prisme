import { Routes } from '@angular/router';
import { authGuard, roleGuard, ROLES_DATA_KEY, startPageGuard } from './core/auth/guards';
import { NoAccess } from './core/layout/no-access';
import { Shell } from './core/layout/shell';

/**
 * Composition root of the features. Features never import each other: the claim page is assembled here from lazy
 * loaded child routes of the claims, workflow, documents and assistant features. Each loadChildren / loadComponent
 * entry is a natural boundary for a future micro frontend (see docs/migration-to-micro-frontends.md).
 */
export const routes: Routes = [
  {
    path: '',
    component: Shell,
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', canActivate: [startPageGuard], children: [] },
      { path: 'no-access', component: NoAccess, title: 'Accès refusé' },
      {
        path: 'claims',
        loadChildren: () => import('./features/claims/claims.routes'),
      },
      {
        path: 'my-claims',
        canActivate: [roleGuard],
        data: { [ROLES_DATA_KEY]: ['CUSTOMER'] },
        title: 'Mes sinistres',
        loadComponent: () =>
          import('./features/claims/my-claims/my-claims').then((m) => m.MyClaims),
      },
      {
        path: 'claims/:claimId',
        canActivate: [roleGuard],
        data: { [ROLES_DATA_KEY]: ['CUSTOMER', 'HANDLER'] },
        loadComponent: () =>
          import('./features/claims/claim-detail/claim-detail').then((m) => m.ClaimDetail),
        children: [
          { path: '', pathMatch: 'full', redirectTo: 'overview' },
          {
            path: 'overview',
            title: 'Sinistre',
            loadComponent: () =>
              import('./features/claims/claim-detail/claim-overview').then((m) => m.ClaimOverview),
          },
          {
            path: 'workflow',
            loadChildren: () => import('./features/workflow/workflow.routes'),
          },
          {
            path: 'documents',
            loadChildren: () => import('./features/documents/documents.routes'),
          },
          {
            path: 'assistant',
            canActivate: [roleGuard],
            data: { [ROLES_DATA_KEY]: ['HANDLER'] },
            loadChildren: () => import('./features/assistant/assistant.routes'),
          },
        ],
      },
      {
        path: 'dashboard',
        canActivate: [roleGuard],
        data: { [ROLES_DATA_KEY]: ['HANDLER', 'ADMIN'] },
        loadChildren: () => import('./features/dashboard/dashboard.routes'),
      },
      {
        path: 'admin',
        canActivate: [roleGuard],
        data: { [ROLES_DATA_KEY]: ['ADMIN'] },
        loadChildren: () => import('./features/admin/admin.routes'),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
