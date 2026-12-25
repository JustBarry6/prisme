import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { KpiCard } from '@shared/ui/kpi-card';
import { LoadingState } from '@shared/ui/loading-state';
import { PageHeader } from '@shared/ui/page-header';
import { SectionCard } from '@shared/ui/section-card';
import { formatHours } from '@shared/utils/durations';
import { ReportsApi } from './data-access/reports-api';
import { StatusChart } from './ui/status-chart';
import { TypeBreakdown } from './ui/type-breakdown';

/** Key figures of the claims operation. */
@Component({
  selector: 'app-dashboard-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    MatButtonModule,
    MatIcon,
    PageHeader,
    SectionCard,
    KpiCard,
    LoadingState,
    StatusChart,
    TypeBreakdown,
  ],
  template: `
    <app-page-header
      icon="monitoring"
      title="Tableau de bord"
      subtitle="Chiffres clés de tous les sinistres"
    >
      <button mat-stroked-button type="button" (click)="summary.reload()">
        <mat-icon>refresh</mat-icon>
        Actualiser
      </button>
    </app-page-header>

    @if (summary.value(); as report) {
      <div class="stack">
        <div class="grid-auto">
          <app-kpi-card
            icon="inventory_2"
            label="Total des sinistres"
            [value]="report.totalClaims"
          />
          <app-kpi-card
            icon="pending_actions"
            label="Sinistres ouverts"
            tone="secondary"
            hint="Ni payés ni refusés"
            [value]="report.openClaims"
            [staggerIndex]="1"
          />
          <app-kpi-card
            icon="task_alt"
            label="Sinistres clos"
            tone="tertiary"
            [value]="report.totalClaims - report.openClaims"
            [staggerIndex]="2"
          />
          <app-kpi-card
            icon="timer"
            label="Délai moyen de traitement"
            tone="neutral"
            hint="De la déclaration au paiement ou au refus"
            [value]="averageProcessingTime()"
            [staggerIndex]="3"
          />
        </div>

        <div class="charts">
          <app-section-card icon="bar_chart" title="Sinistres par statut" [staggerIndex]="1">
            <app-status-chart [counts]="report.claimsByStatus" />
          </app-section-card>
          <app-section-card icon="category" title="Sinistres par type" [staggerIndex]="2">
            <app-type-breakdown [counts]="report.claimsByType" />
          </app-section-card>
        </div>
      </div>
    } @else if (summary.isLoading()) {
      <app-loading-state [lines]="6" />
    }
  `,
  styles: `
    .charts {
      display: grid;
      gap: var(--space-6);
      grid-template-columns: repeat(auto-fit, minmax(340px, 1fr));
      align-items: start;
    }
  `,
})
export class DashboardPage {
  private readonly reportsApi = inject(ReportsApi);
  protected readonly summary = rxResource({ stream: () => this.reportsApi.summary() });

  protected readonly averageProcessingTime = computed(() => {
    const hours = this.summary.value()?.averageProcessingHours;
    return hours === null || hours === undefined ? '–' : formatHours(hours);
  });
}
