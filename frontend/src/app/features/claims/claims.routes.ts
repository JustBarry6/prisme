import { DateAdapter, provideNativeDateAdapter } from '@angular/material/core';
import { MatDatepickerIntl } from '@angular/material/datepicker';
import { Routes } from '@angular/router';
import { roleGuard, ROLES_DATA_KEY } from '@core/auth/guards';
import { FrenchDateAdapter } from '@shared/utils/french-date-adapter';
import { FrenchDatepickerIntl } from './ui/material-labels';

export default [
  {
    path: '',
    providers: [
      provideNativeDateAdapter(),
      { provide: DateAdapter, useClass: FrenchDateAdapter },
      { provide: MatDatepickerIntl, useClass: FrenchDatepickerIntl },
    ],
    children: [
      {
        path: '',
        pathMatch: 'full',
        canActivate: [roleGuard],
        data: { [ROLES_DATA_KEY]: ['HANDLER'] },
        title: 'Sinistres',
        loadComponent: () => import('./claim-list/claim-list').then((m) => m.ClaimList),
      },
      {
        path: 'new',
        canActivate: [roleGuard],
        data: { [ROLES_DATA_KEY]: ['CUSTOMER'] },
        title: 'Déclarer un sinistre',
        loadComponent: () => import('./claim-submit/claim-submit').then((m) => m.ClaimSubmit),
      },
    ],
  },
] satisfies Routes;
