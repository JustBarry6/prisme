import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { rxResource, takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIcon } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { debounceTime } from 'rxjs';
import { RUNTIME_CONFIG } from '@core/config/runtime-config';
import { CLAIM_STATUSES, ClaimStatus } from '@shared/models/claim-status';
import { CLAIM_TYPES, ClaimType } from '@shared/models/claim-type';
import { DEFAULT_PAGE_SIZE, PageRequest } from '@shared/models/page';
import { ClaimStatusLabelPipe, ClaimTypeLabelPipe } from '@shared/ui/label.pipes';
import { PageHeader } from '@shared/ui/page-header';
import { SectionCard } from '@shared/ui/section-card';
import { toIsoDate } from '@shared/utils/dates';
import { ClaimFilter, EMPTY_CLAIM_FILTER } from '../data-access/claim.model';
import { ClaimsApi } from '../data-access/claims-api';
import { ClaimTable } from '../ui/claim-table';

/** Debounce for filter inputs, so typing an amount does not send a request per key stroke. */
const FILTER_DEBOUNCE_MS = 300;

/** Handler work list: all claims with server side filtering, sorting and pagination. */
@Component({
  selector: 'app-claim-list',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatDatepickerModule,
    MatButtonModule,
    MatIcon,
    PageHeader,
    SectionCard,
    ClaimTable,
    ClaimStatusLabelPipe,
    ClaimTypeLabelPipe,
  ],
  templateUrl: './claim-list.html',
})
export class ClaimList {
  private readonly claimsApi = inject(ClaimsApi);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly statuses = CLAIM_STATUSES;
  protected readonly types = CLAIM_TYPES;
  protected readonly currency = inject(RUNTIME_CONFIG).currency;

  protected readonly filterForm = this.fb.group({
    status: this.fb.control<ClaimStatus | null>(null),
    type: this.fb.control<ClaimType | null>(null),
    submittedFrom: this.fb.control<Date | null>(null),
    submittedTo: this.fb.control<Date | null>(null),
    minAmount: this.fb.control<number | null>(null),
    maxAmount: this.fb.control<number | null>(null),
  });

  private readonly filter = signal<ClaimFilter>(EMPTY_CLAIM_FILTER);
  protected readonly pageRequest = signal<PageRequest>({
    page: 0,
    size: DEFAULT_PAGE_SIZE,
    sort: 'submittedAt',
    direction: 'desc',
  });

  protected readonly claims = rxResource({
    params: () => ({ filter: this.filter(), pageRequest: this.pageRequest() }),
    stream: ({ params }) => this.claimsApi.search(params.filter, params.pageRequest),
  });

  constructor() {
    this.filterForm.valueChanges
      .pipe(debounceTime(FILTER_DEBOUNCE_MS), takeUntilDestroyed())
      .subscribe(() => this.applyFilter());
  }

  protected resetFilter(): void {
    this.filterForm.reset();
  }

  protected changePage(pageRequest: PageRequest): void {
    this.pageRequest.set(pageRequest);
  }

  private applyFilter(): void {
    const value = this.filterForm.getRawValue();
    this.filter.set({
      status: value.status,
      type: value.type,
      submittedFrom: toIsoDate(value.submittedFrom),
      submittedTo: toIsoDate(value.submittedTo),
      minAmount: value.minAmount,
      maxAmount: value.maxAmount,
    });
    this.pageRequest.update((request) => ({ ...request, page: 0 }));
  }
}
