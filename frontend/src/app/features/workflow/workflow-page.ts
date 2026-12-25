import { ChangeDetectionStrategy, Component, computed, inject, input, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIcon } from '@angular/material/icon';
import { filter, finalize, switchMap } from 'rxjs';
import { CurrentUser } from '@core/auth/current-user';
import { Notifier } from '@core/notifications/notifier';
import { CLAIM_STATUS_LABELS, ClaimStatus } from '@shared/models/claim-status';
import { DetailItem, DetailList } from '@shared/ui/detail-list';
import { LoadingState } from '@shared/ui/loading-state';
import { MoneyPipe } from '@shared/ui/money.pipe';
import { SectionCard } from '@shared/ui/section-card';
import { StatusChip } from '@shared/ui/status-chip';
import {
  TRANSITION_ACTIONS,
  TransitionAction,
  TransitionRequest,
  Workflow,
} from './data-access/workflow.model';
import { WorkflowApi } from './data-access/workflow-api';
import { HistoryTimeline } from './ui/history-timeline';
import { StatusJourney } from './ui/status-journey';
import { TransitionDialog, TransitionDialogData } from './ui/transition-dialog';

interface AvailableAction {
  target: ClaimStatus;
  action: TransitionAction;
}

/** Workflow tab: where the claim stands, what the handler can do next and the complete audit history. */
@Component({
  selector: 'app-workflow-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    MatButtonModule,
    MatIcon,
    SectionCard,
    DetailList,
    DetailItem,
    LoadingState,
    StatusChip,
    MoneyPipe,
    StatusJourney,
    HistoryTimeline,
  ],
  templateUrl: './workflow-page.html',
  styleUrl: './workflow-page.scss',
})
export class WorkflowPage {
  private readonly workflowApi = inject(WorkflowApi);
  private readonly dialog = inject(MatDialog);
  private readonly notifier = inject(Notifier);
  private readonly currentUser = inject(CurrentUser);

  /** Bound from the :claimId parameter of the parent route. */
  readonly claimId = input.required<string>();

  protected readonly saving = signal(false);
  protected readonly workflow = rxResource({
    params: () => this.claimId(),
    stream: ({ params }) => this.workflowApi.get(params),
  });

  protected readonly actions = computed<AvailableAction[]>(() =>
    (this.workflow.value()?.availableTransitions ?? []).flatMap((target) => {
      const action = TRANSITION_ACTIONS[target];
      return action ? [{ target, action }] : [];
    }),
  );

  /** Status a rejected claim had before the rejection, for the journey. */
  protected readonly rejectedFrom = computed(() => {
    const history = this.workflow.value()?.history ?? [];
    return history.find((entry) => entry.toStatus === 'REJECTED')?.fromStatus ?? null;
  });

  protected start(available: AvailableAction, workflow: Workflow): void {
    const data: TransitionDialogData = {
      target: available.target,
      action: available.action,
      claimedAmount: workflow.claimedAmount,
      seniorApprovalThreshold: workflow.seniorApprovalThreshold,
      isSeniorHandler: this.currentUser.hasAnyRole(['SENIOR_HANDLER']),
    };
    this.dialog
      .open<TransitionDialog, TransitionDialogData, TransitionRequest>(TransitionDialog, {
        data,
        width: '520px',
        autoFocus: 'first-tabbable',
      })
      .afterClosed()
      .pipe(
        filter((request): request is TransitionRequest => request !== undefined),
        switchMap((request) => {
          this.saving.set(true);
          return this.workflowApi
            .transition(this.claimId(), request)
            .pipe(finalize(() => this.saving.set(false)));
        }),
      )
      .subscribe((updated) => {
        this.workflow.set(updated);
        this.notifier.success(
          `Nouveau statut du sinistre : ${CLAIM_STATUS_LABELS[updated.status]}`,
        );
      });
  }
}
