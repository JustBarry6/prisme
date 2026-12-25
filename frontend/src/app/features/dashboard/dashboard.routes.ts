import { Routes } from '@angular/router';
import { BarController, BarElement, CategoryScale, LinearScale, Tooltip } from 'chart.js';
import { provideCharts } from 'ng2-charts';

export default [
  {
    path: '',
    title: 'Tableau de bord',
    // Only the chart.js parts that are used, and only in this lazy loaded feature
    providers: [
      provideCharts({
        registerables: [BarController, BarElement, CategoryScale, LinearScale, Tooltip],
      }),
    ],
    loadComponent: () => import('./dashboard-page').then((m) => m.DashboardPage),
  },
] satisfies Routes;
