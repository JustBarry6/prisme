import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { ChartConfiguration } from 'chart.js';
import { BaseChartDirective } from 'ng2-charts';
import {
  CLAIM_STATUS_LABELS,
  CLAIM_STATUSES,
  ClaimStatus,
  statusColorToken,
} from '@shared/models/claim-status';

/**
 * Resolves a design token to a plain color. The raw token can be an expression such as light-dark(), which a canvas
 * cannot read and paints black, so the browser computes it on a temporary element.
 */
function themeColor(token: string): string {
  const probe = document.createElement('span');
  probe.style.color = `var(${token})`;
  document.body.append(probe);
  const color = getComputedStyle(probe).color;
  probe.remove();
  return color;
}

const BAR_RADIUS_PX = 4;
const MAX_BAR_THICKNESS_PX = 36;

/**
 * Claims per status as a bar chart: every bar has the color of its status chip, no legend (the axis names the bars),
 * recessive grid, values in a tooltip and in an accessible data table.
 */
@Component({
  selector: 'app-status-chart',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [BaseChartDirective],
  template: `
    <div class="chart">
      <canvas
        baseChart
        type="bar"
        [data]="data()"
        [options]="options"
        role="img"
        [attr.aria-label]="ariaLabel()"
      ></canvas>
    </div>
    <details>
      <summary>Afficher en tableau</summary>
      <table>
        <thead>
          <tr>
            <th scope="col">Statut</th>
            <th scope="col">Sinistres</th>
          </tr>
        </thead>
        <tbody>
          @for (row of rows(); track row.status) {
            <tr>
              <td>{{ row.label }}</td>
              <td>{{ row.count }}</td>
            </tr>
          }
        </tbody>
      </table>
    </details>
  `,
  styles: `
    .chart {
      position: relative;
      height: 280px;
    }
    details {
      margin-top: var(--space-4);
      color: var(--mat-sys-on-surface-variant);
    }
    summary {
      cursor: pointer;
      font: var(--mat-sys-label-large);
    }
    table {
      margin-top: var(--space-2);
      border-collapse: collapse;
    }
    th,
    td {
      padding: var(--space-1) var(--space-4) var(--space-1) 0;
      text-align: left;
    }
    td:last-child {
      font-variant-numeric: tabular-nums;
      text-align: right;
    }
  `,
})
export class StatusChart {
  readonly counts = input.required<Record<ClaimStatus, number>>();

  protected readonly rows = computed(() =>
    CLAIM_STATUSES.map((status) => ({
      status,
      label: CLAIM_STATUS_LABELS[status],
      count: this.counts()[status] ?? 0,
    })),
  );

  protected readonly ariaLabel = computed(
    () =>
      'Sinistres par statut : ' +
      this.rows()
        .map((row) => `${row.label} ${row.count}`)
        .join(', '),
  );

  protected readonly data = computed<ChartConfiguration<'bar'>['data']>(() => ({
    labels: this.rows().map((row) => row.label),
    datasets: [
      {
        label: 'Sinistres',
        data: this.rows().map((row) => row.count),
        backgroundColor: this.rows().map((row) => themeColor(statusColorToken(row.status))),
        borderRadius: { topLeft: BAR_RADIUS_PX, topRight: BAR_RADIUS_PX },
        borderSkipped: 'bottom',
        maxBarThickness: MAX_BAR_THICKNESS_PX,
      },
    ],
  }));

  protected readonly options: ChartConfiguration<'bar'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    animation: { duration: 600, easing: 'easeOutQuart' },
    plugins: {
      legend: { display: false },
      tooltip: {
        backgroundColor: themeColor('--mat-sys-inverse-surface'),
        titleColor: themeColor('--mat-sys-inverse-on-surface'),
        bodyColor: themeColor('--mat-sys-inverse-on-surface'),
        displayColors: false,
        padding: 10,
      },
    },
    scales: {
      x: {
        grid: { display: false },
        border: { color: themeColor('--mat-sys-outline-variant') },
        ticks: { color: themeColor('--mat-sys-on-surface-variant') },
      },
      y: {
        beginAtZero: true,
        ticks: { precision: 0, color: themeColor('--mat-sys-on-surface-variant') },
        grid: { color: themeColor('--mat-sys-surface-container-highest') },
        border: { display: false },
      },
    },
  };
}
