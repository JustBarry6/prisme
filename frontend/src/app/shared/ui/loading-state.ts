import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

/** Skeleton placeholder while data is loading; avoids layout jumps compared to a spinner. */
@Component({
  selector: 'app-loading-state',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { role: 'status', 'aria-live': 'polite', class: 'enter-fade' },
  template: `
    <span class="visually-hidden">Chargement</span>
    @for (line of lineIndexes(); track line) {
      <span class="line" [class.short]="(line + 1) % linesPerParagraph === 0"></span>
    }
  `,
  styles: `
    :host {
      display: flex;
      flex-direction: column;
      gap: var(--space-3);
      padding: var(--space-4) 0;
    }
    .line {
      height: 16px;
      border-radius: var(--radius-sm);
      background: linear-gradient(
        90deg,
        var(--mat-sys-surface-container-high) 25%,
        var(--mat-sys-surface-container-highest) 50%,
        var(--mat-sys-surface-container-high) 75%
      );
      background-size: 200% 100%;
      animation: shimmer 1.4s linear infinite;
    }
    .line.short {
      width: 60%;
    }
    .visually-hidden {
      position: absolute;
      width: 1px;
      height: 1px;
      overflow: hidden;
      clip: rect(0 0 0 0);
    }
  `,
})
export class LoadingState {
  readonly lines = input(3);
  /** Every n-th line is shorter, which reads like the end of a paragraph. */
  protected readonly linesPerParagraph = 3;
  protected readonly lineIndexes = computed(() =>
    Array.from({ length: this.lines() }, (_, i) => i),
  );
}
