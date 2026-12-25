import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { CLAIM_STATUS_LABELS, ClaimStatus } from '../models/claim-status';

/** Colored label for a claim status, used in lists and on the claim page. */
@Component({
  selector: 'app-status-chip',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: {
    class: 'status-chip',
    '[attr.data-status]': 'status()',
  },
  template: `<span class="dot" aria-hidden="true"></span>{{ label() }}`,
  styles: `
    :host {
      display: inline-flex;
      align-items: center;
      gap: var(--space-2);
      padding: var(--space-1) var(--space-3);
      border-radius: var(--radius-pill);
      font: var(--mat-sys-label-medium);
      white-space: nowrap;
      background: var(--status-background);
      color: var(--status-foreground);
      transition:
        background-color var(--motion-medium) var(--motion-standard),
        color var(--motion-medium) var(--motion-standard);
    }
    .dot {
      width: 8px;
      height: 8px;
      border-radius: var(--radius-pill);
      background: currentColor;
    }
    :host([data-status='IN_REVIEW']) .dot,
    :host([data-status='ASSESSMENT']) .dot {
      animation: pulse 1.6s var(--motion-standard) infinite;
    }
    @keyframes pulse {
      50% {
        opacity: 0.35;
      }
    }
    :host([data-status='SUBMITTED']) {
      --status-background: var(--mat-sys-surface-container-highest);
      --status-foreground: var(--mat-sys-on-surface);
    }
    :host([data-status='IN_REVIEW']),
    :host([data-status='ASSESSMENT']) {
      --status-background: var(--mat-sys-secondary-container);
      --status-foreground: var(--mat-sys-on-secondary-container);
    }
    :host([data-status='APPROVED']),
    :host([data-status='PAID']) {
      --status-background: var(--mat-sys-primary-container);
      --status-foreground: var(--mat-sys-on-primary-container);
    }
    :host([data-status='REJECTED']) {
      --status-background: var(--mat-sys-error-container);
      --status-foreground: var(--mat-sys-on-error-container);
    }
  `,
})
export class StatusChip {
  readonly status = input.required<ClaimStatus>();
  protected readonly label = computed(() => CLAIM_STATUS_LABELS[this.status()]);
}
