import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { CLAIM_STATUS_LABELS, ClaimStatus, statusColorToken } from '../models/claim-status';

/** Colored label for a claim status, used in lists and on the claim page. */
@Component({
  selector: 'app-status-chip',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: {
    class: 'status-chip',
    '[attr.data-status]': 'status()',
    '[style.--status-foreground]': 'foreground()',
    '[style.--status-background]': 'background()',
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
  `,
})
export class StatusChip {
  readonly status = input.required<ClaimStatus>();
  protected readonly foreground = computed(() => `var(${statusColorToken(this.status())})`);
  protected readonly background = computed(() => `var(${statusColorToken(this.status())}-tint)`);
  protected readonly label = computed(() => CLAIM_STATUS_LABELS[this.status()]);
}
