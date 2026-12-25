import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { CLAIM_TYPES, ClaimType } from '@shared/models/claim-type';
import { ClaimTypeBadge } from '@shared/ui/claim-type-badge';

/** Claims per type as labelled horizontal meters, sorted by count. */
@Component({
  selector: 'app-type-breakdown',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ClaimTypeBadge],
  template: `
    <ul>
      @for (row of rows(); track row.type; let index = $index) {
        <li class="enter-rise" [style.--stagger-index]="index">
          <app-claim-type-badge [type]="row.type" />
          <span class="count">{{ row.count }}</span>
          <span class="track" aria-hidden="true">
            <span class="fill" [style.width.%]="row.share"></span>
          </span>
        </li>
      }
    </ul>
  `,
  styles: `
    ul {
      display: flex;
      flex-direction: column;
      gap: var(--space-4);
      margin: 0;
      padding: 0;
      list-style: none;
    }
    li {
      display: grid;
      grid-template-columns: 1fr auto;
      gap: var(--space-2);
    }
    .count {
      font-variant-numeric: tabular-nums;
      font: var(--mat-sys-title-small);
    }
    .track {
      grid-column: 1 / -1;
      height: 8px;
      border-radius: var(--radius-pill);
      background: var(--mat-sys-surface-container-highest);
      overflow: hidden;
    }
    .fill {
      display: block;
      height: 100%;
      border-radius: var(--radius-pill);
      background: var(--mat-sys-primary);
      transform-origin: left;
      animation: grow var(--motion-long) var(--motion-emphasized-decelerate) both;
    }
    @keyframes grow {
      from {
        transform: scaleX(0);
      }
    }
  `,
})
export class TypeBreakdown {
  readonly counts = input.required<Record<ClaimType, number>>();

  protected readonly rows = computed(() => {
    const counts = this.counts();
    const max = Math.max(1, ...CLAIM_TYPES.map((type) => counts[type] ?? 0));
    return CLAIM_TYPES.map((type) => ({ type, count: counts[type] ?? 0 }))
      .sort((a, b) => b.count - a.count)
      .map((row) => ({ ...row, share: (row.count / max) * 100 }));
  });
}
