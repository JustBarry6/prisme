import { DatePipe, DecimalPipe } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  computed,
  effect,
  inject,
  input,
  signal,
} from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { Observable, finalize } from 'rxjs';
import { RUNTIME_CONFIG } from '@core/config/runtime-config';
import { Notifier } from '@core/notifications/notifier';
import { ClaimType } from '@shared/models/claim-type';
import { ClaimTypeBadge } from '@shared/ui/claim-type-badge';
import { ClaimTypePicker } from '@shared/ui/claim-type-picker';
import { DetailItem, DetailList } from '@shared/ui/detail-list';
import { EmptyState } from '@shared/ui/empty-state';
import { LoadingState } from '@shared/ui/loading-state';
import { SectionCard } from '@shared/ui/section-card';
import { AssistantApi, ClaimAnalysis } from './data-access/assistant-api';

/**
 * Assistant tab: requests an analysis, shows the suggestion and lets the handler accept (with a possibly corrected
 * category) or dismiss it. The assistant never changes a claim on its own.
 */
@Component({
  selector: 'app-assistant-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    ReactiveFormsModule,
    MatButtonModule,
    MatIcon,
    DatePipe,
    DecimalPipe,
    SectionCard,
    DetailList,
    DetailItem,
    EmptyState,
    LoadingState,
    ClaimTypeBadge,
    ClaimTypePicker,
  ],
  templateUrl: './assistant-page.html',
  styleUrl: './assistant-page.scss',
})
export class AssistantPage {
  private readonly assistantApi = inject(AssistantApi);
  private readonly notifier = inject(Notifier);
  private readonly pollIntervalMs = inject(RUNTIME_CONFIG).assistant.pollIntervalMs;

  /** Bound from the :claimId parameter of the parent route. */
  readonly claimId = input.required<string>();

  protected readonly busy = signal(false);
  protected readonly category = new FormControl<ClaimType | null>(null);

  protected readonly analysis = rxResource({
    params: () => this.claimId(),
    stream: ({ params }) => this.assistantApi.latest(params),
  });

  protected readonly pending = computed(() => this.analysis.value()?.status === 'PENDING');

  constructor() {
    // Poll while the model is working; stops as soon as the analysis is finished
    effect((onCleanup) => {
      if (this.pending()) {
        const timer = setTimeout(() => this.analysis.reload(), this.pollIntervalMs);
        onCleanup(() => clearTimeout(timer));
      }
    });
    // Pre-select the suggested category, the handler may change it before accepting
    effect(() => this.category.setValue(this.analysis.value()?.suggestedCategory ?? null));
  }

  protected requestAnalysis(): void {
    this.run(this.assistantApi.request(this.claimId()));
  }

  protected accept(analysis: ClaimAnalysis): void {
    const category = this.category.value;
    if (category) {
      this.run(this.assistantApi.accept(analysis.id, category), 'Catégorie confirmée');
    }
  }

  protected dismiss(analysis: ClaimAnalysis): void {
    this.run(this.assistantApi.dismiss(analysis.id), 'Suggestion écartée');
  }

  private run(request: Observable<ClaimAnalysis>, successMessage?: string): void {
    this.busy.set(true);
    request.pipe(finalize(() => this.busy.set(false))).subscribe((analysis) => {
      this.analysis.set(analysis);
      if (successMessage) {
        this.notifier.success(successMessage);
      }
    });
  }
}
