import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { MatPaginatorIntl, MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSortModule, Sort } from '@angular/material/sort';
import { MatTableModule } from '@angular/material/table';
import { RouterLink } from '@angular/router';
import { Page, PAGE_SIZE_OPTIONS, PageRequest } from '@shared/models/page';
import { ClaimTypeBadge } from '@shared/ui/claim-type-badge';
import { EmptyState } from '@shared/ui/empty-state';
import { MoneyPipe } from '@shared/ui/money.pipe';
import { StatusChip } from '@shared/ui/status-chip';
import { ClaimSummary } from '../data-access/claim.model';
import { FrenchPaginatorIntl } from './material-labels';

/**
 * Paginated, sortable table of claims. Pagination and sorting happen on the server: the table only emits the new
 * page request and renders the page it receives.
 */
@Component({
  selector: 'app-claim-table',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    MatTableModule,
    MatSortModule,
    MatPaginatorModule,
    MatProgressBarModule,
    RouterLink,
    DatePipe,
    MoneyPipe,
    StatusChip,
    ClaimTypeBadge,
    EmptyState,
  ],
  providers: [{ provide: MatPaginatorIntl, useClass: FrenchPaginatorIntl }],
  template: `
    <div class="progress">
      @if (loading()) {
        <mat-progress-bar mode="indeterminate" />
      }
    </div>
    @if (page(); as page) {
      @if (page.content.length === 0) {
        <app-empty-state icon="search_off" [message]="emptyMessage()" />
      } @else {
        <table
          mat-table
          [dataSource]="page.content"
          matSort
          [matSortActive]="pageRequest().sort ?? ''"
          [matSortDirection]="pageRequest().direction ?? 'asc'"
          (matSortChange)="onSort($event)"
        >
          <ng-container matColumnDef="claimNumber">
            <th mat-header-cell *matHeaderCellDef mat-sort-header sortActionDescription="Trier">
              Sinistre
            </th>
            <td mat-cell *matCellDef="let claim" class="claim-number">{{ claim.claimNumber }}</td>
          </ng-container>
          <ng-container matColumnDef="type">
            <th mat-header-cell *matHeaderCellDef mat-sort-header sortActionDescription="Trier">
              Type
            </th>
            <td mat-cell *matCellDef="let claim"><app-claim-type-badge [type]="claim.type" /></td>
          </ng-container>
          <ng-container matColumnDef="status">
            <th mat-header-cell *matHeaderCellDef mat-sort-header sortActionDescription="Trier">
              Statut
            </th>
            <td mat-cell *matCellDef="let claim"><app-status-chip [status]="claim.status" /></td>
          </ng-container>
          <ng-container matColumnDef="incidentDate">
            <th mat-header-cell *matHeaderCellDef mat-sort-header sortActionDescription="Trier">
              Survenu le
            </th>
            <td mat-cell *matCellDef="let claim">{{ claim.incidentDate | date: 'mediumDate' }}</td>
          </ng-container>
          <ng-container matColumnDef="submittedAt">
            <th mat-header-cell *matHeaderCellDef mat-sort-header sortActionDescription="Trier">
              Déclaré le
            </th>
            <td mat-cell *matCellDef="let claim">{{ claim.submittedAt | date: 'medium' }}</td>
          </ng-container>
          <ng-container matColumnDef="claimedAmount">
            <th
              mat-header-cell
              *matHeaderCellDef
              mat-sort-header
              sortActionDescription="Trier"
              arrowPosition="before"
              class="amount"
            >
              Montant
            </th>
            <td mat-cell *matCellDef="let claim" class="amount">
              {{ claim.claimedAmount | money }}
            </td>
          </ng-container>

          <tr mat-header-row *matHeaderRowDef="columns"></tr>
          <tr
            mat-row
            *matRowDef="let claim; columns: columns; let index = index"
            class="row enter-rise"
            [style.--stagger-index]="index"
            [routerLink]="['/claims', claim.id]"
            tabindex="0"
            [attr.aria-label]="'Ouvrir le sinistre ' + claim.claimNumber"
          ></tr>
        </table>
        <mat-paginator
          [length]="page.totalElements"
          [pageIndex]="page.page"
          [pageSize]="page.size"
          [pageSizeOptions]="pageSizeOptions"
          (page)="onPage($event)"
          showFirstLastButtons
        />
      }
    }
  `,
  styles: `
    :host {
      display: block;
      overflow-x: auto;
    }
    .progress {
      height: 4px;
    }
    table {
      width: 100%;
      background: transparent;
    }
    .row {
      cursor: pointer;
      transition: background-color var(--motion-short) var(--motion-standard);
    }
    .row:hover,
    .row:focus-visible {
      background: var(--mat-sys-surface-container);
      outline: none;
    }
    .claim-number {
      font-weight: 500;
      font-variant-numeric: tabular-nums;
    }
    .amount {
      text-align: right;
      font-variant-numeric: tabular-nums;
    }
    mat-paginator {
      background: transparent;
    }
  `,
})
export class ClaimTable {
  readonly page = input<Page<ClaimSummary>>();
  readonly pageRequest = input.required<PageRequest>();
  readonly loading = input(false);
  readonly emptyMessage = input('Aucun sinistre trouvé');
  readonly pageRequestChange = output<PageRequest>();

  protected readonly columns = [
    'claimNumber',
    'type',
    'status',
    'incidentDate',
    'submittedAt',
    'claimedAmount',
  ];
  protected readonly pageSizeOptions = PAGE_SIZE_OPTIONS;

  protected onSort(sort: Sort): void {
    this.pageRequestChange.emit({
      ...this.pageRequest(),
      page: 0,
      sort: sort.direction ? sort.active : undefined,
      direction: sort.direction || undefined,
    });
  }

  protected onPage(event: PageEvent): void {
    this.pageRequestChange.emit({
      ...this.pageRequest(),
      page: event.pageIndex,
      size: event.pageSize,
    });
  }
}
