import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { StatusChip } from '@shared/ui/status-chip';
import { HistoryEntry } from '../data-access/workflow.model';

/** Audit history of a claim, newest entry first. */
@Component({
  selector: 'app-history-timeline',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [StatusChip, DatePipe],
  template: `
    <ol>
      @for (entry of entries(); track entry.id; let index = $index) {
        <li class="enter-rise" [style.--stagger-index]="index">
          <span class="dot" aria-hidden="true"></span>
          <div class="entry">
            <div class="headline">
              <app-status-chip [status]="entry.toStatus" />
              <time [attr.datetime]="entry.occurredAt">{{
                entry.occurredAt | date: 'medium'
              }}</time>
            </div>
            <span class="actor">par {{ entry.actorName }}</span>
            @if (entry.comment) {
              <blockquote>{{ entry.comment }}</blockquote>
            }
          </div>
        </li>
      }
    </ol>
  `,
  styles: `
    ol {
      position: relative;
      margin: 0;
      padding: 0 0 0 var(--space-6);
      list-style: none;
    }
    ol::before {
      content: '';
      position: absolute;
      top: var(--space-2);
      bottom: var(--space-2);
      left: 7px;
      width: 2px;
      background: var(--mat-sys-outline-variant);
    }
    li {
      position: relative;
      padding-bottom: var(--space-5);
    }
    .dot {
      position: absolute;
      left: calc(-1 * var(--space-6));
      top: 6px;
      width: 12px;
      height: 12px;
      border-radius: var(--radius-pill);
      border: 2px solid var(--mat-sys-primary);
      background: var(--mat-sys-surface);
    }
    li:first-child .dot {
      background: var(--mat-sys-primary);
    }
    .headline {
      display: flex;
      align-items: center;
      gap: var(--space-3);
      flex-wrap: wrap;
    }
    time,
    .actor {
      color: var(--mat-sys-on-surface-variant);
      font: var(--mat-sys-body-small);
    }
    .actor {
      display: block;
      margin-top: var(--space-1);
    }
    blockquote {
      margin: var(--space-2) 0 0;
      padding: var(--space-3) var(--space-4);
      border-left: 3px solid var(--mat-sys-primary);
      border-radius: 0 var(--radius-sm) var(--radius-sm) 0;
      background: var(--mat-sys-surface-container);
      white-space: pre-line;
    }
  `,
})
export class HistoryTimeline {
  readonly history = input.required<HistoryEntry[]>();
  protected readonly entries = computed(() => [...this.history()].reverse());
}
