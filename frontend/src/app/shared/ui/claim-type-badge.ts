import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { MatIcon } from '@angular/material/icon';
import { CLAIM_TYPE_ICONS, CLAIM_TYPE_LABELS, ClaimType } from '../models/claim-type';

/** Claim type shown with its icon. */
@Component({
  selector: 'app-claim-type-badge',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatIcon],
  template: `
    <mat-icon aria-hidden="true">{{ icon() }}</mat-icon>
    <span>{{ label() }}</span>
  `,
  styles: `
    :host {
      display: inline-flex;
      align-items: center;
      gap: var(--space-2);
    }
    mat-icon {
      color: var(--mat-sys-primary);
      font-size: 20px;
      width: 20px;
      height: 20px;
    }
  `,
})
export class ClaimTypeBadge {
  readonly type = input.required<ClaimType>();
  protected readonly icon = computed(() => CLAIM_TYPE_ICONS[this.type()]);
  protected readonly label = computed(() => CLAIM_TYPE_LABELS[this.type()]);
}
