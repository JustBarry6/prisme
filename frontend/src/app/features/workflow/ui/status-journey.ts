import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { MatIcon } from '@angular/material/icon';
import { CLAIM_STATUS_LABELS, ClaimStatus } from '@shared/models/claim-status';
import { HAPPY_PATH } from '../data-access/workflow.model';

type StepState = 'done' | 'current' | 'upcoming';

/** Visual progress of a claim along the workflow; a rejection is shown as the end of the journey. */
@Component({
  selector: 'app-status-journey',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatIcon],
  host: { role: 'list', 'aria-label': 'Avancement du sinistre', '[class.rejected]': 'rejected()' },
  template: `
    @for (step of steps(); track step.status; let index = $index) {
      <div
        class="step enter-scale"
        role="listitem"
        [style.--stagger-index]="index"
        [attr.data-state]="step.state"
        [attr.aria-current]="step.state === 'current' ? 'step' : null"
      >
        <span class="marker">
          @switch (step.state) {
            @case ('done') {
              <mat-icon>check</mat-icon>
            }
            @case ('current') {
              <mat-icon>{{ rejected() ? 'block' : 'radio_button_checked' }}</mat-icon>
            }
            @default {
              <span class="number">{{ index + 1 }}</span>
            }
          }
        </span>
        <span class="label">{{ step.label }}</span>
      </div>
    }
  `,
  styles: `
    :host {
      display: flex;
      gap: var(--space-2);
      overflow-x: auto;
      padding-bottom: var(--space-2);
    }
    .step {
      position: relative;
      flex: 1 1 0;
      min-width: 96px;
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: var(--space-2);
      text-align: center;
    }
    .step:not(:last-child)::after {
      content: '';
      position: absolute;
      top: 18px;
      left: calc(50% + 24px);
      right: calc(-50% + 24px);
      height: 2px;
      border-radius: 1px;
      background: var(--mat-sys-outline-variant);
    }
    .step[data-state='done']::after {
      background: var(--mat-sys-primary);
    }
    .marker {
      display: grid;
      place-items: center;
      width: 36px;
      height: 36px;
      border-radius: var(--radius-pill);
      border: 2px solid var(--mat-sys-outline-variant);
      color: var(--mat-sys-on-surface-variant);
      background: var(--mat-sys-surface);
      transition: all var(--motion-medium) var(--motion-standard);
    }
    .step[data-state='done'] .marker {
      border-color: var(--mat-sys-primary);
      background: var(--mat-sys-primary);
      color: var(--mat-sys-on-primary);
    }
    .step[data-state='current'] .marker {
      border-color: var(--journey-accent);
      color: var(--journey-accent);
      box-shadow: 0 0 0 6px color-mix(in srgb, var(--journey-accent) 18%, transparent);
    }
    :host {
      --journey-accent: var(--mat-sys-primary);
    }
    :host(.rejected) {
      --journey-accent: var(--mat-sys-error);
    }
    .marker mat-icon {
      font-size: 20px;
      width: 20px;
      height: 20px;
    }
    .number {
      font: var(--mat-sys-label-large);
    }
    .label {
      font: var(--mat-sys-label-large);
      color: var(--mat-sys-on-surface-variant);
    }
    .step[data-state='current'] .label {
      color: var(--journey-accent);
    }
  `,
})
export class StatusJourney {
  readonly status = input.required<ClaimStatus>();
  /** The status a rejected claim had before the rejection, to show how far it got. */
  readonly rejectedFrom = input<ClaimStatus | null>(null);

  protected readonly rejected = computed(() => this.status() === 'REJECTED');

  protected readonly steps = computed(() => {
    const status = this.status();
    if (this.rejected()) {
      const reached = HAPPY_PATH.indexOf(this.rejectedFrom() ?? 'SUBMITTED');
      return [
        ...HAPPY_PATH.slice(0, reached + 1).map((step) => this.step(step, 'done')),
        this.step('REJECTED', 'current'),
      ];
    }
    const currentIndex = HAPPY_PATH.indexOf(status);
    return HAPPY_PATH.map((step, index) =>
      this.step(
        step,
        index < currentIndex ? 'done' : index === currentIndex ? 'current' : 'upcoming',
      ),
    );
  });

  private step(status: ClaimStatus, state: StepState) {
    return { status, state, label: CLAIM_STATUS_LABELS[status] };
  }
}
