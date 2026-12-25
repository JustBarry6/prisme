import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { MatIcon } from '@angular/material/icon';

/** The primary tile is the one figure of a group that stands out. */
export type KpiTone = 'primary' | 'neutral';

/** Key figure tile: icon, value and label. */
@Component({
  selector: 'app-kpi-card',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatIcon],
  host: {
    class: 'enter-scale interactive',
    '[attr.data-tone]': 'tone()',
    '[style.--stagger-index]': 'staggerIndex()',
  },
  template: `
    <span class="icon" aria-hidden="true"
      ><mat-icon>{{ icon() }}</mat-icon></span
    >
    <span class="value">{{ value() }}</span>
    <span class="label">{{ label() }}</span>
    @if (hint()) {
      <span class="hint">{{ hint() }}</span>
    }
  `,
  styles: `
    :host {
      position: relative;
      display: flex;
      flex-direction: column;
      gap: var(--space-1);
      padding: var(--space-5) var(--space-6);
      border-radius: var(--radius-lg);
      border: 1px solid var(--mat-sys-outline-variant);
      background: var(--tone-surface);
      color: var(--tone-text);
      --tone-surface: var(--mat-sys-surface);
      --tone-text: var(--mat-sys-on-surface);
      --tone-muted: var(--mat-sys-on-surface-variant);
    }
    :host([data-tone='primary']) {
      --tone-surface: var(--mat-sys-primary);
      --tone-text: var(--mat-sys-on-primary);
      --tone-muted: var(--panel-text);
      border-color: transparent;
    }
    .icon {
      position: absolute;
      top: var(--space-5);
      right: var(--space-5);
      color: var(--tone-muted);
    }
    .value {
      font: var(--mat-sys-display-medium);
      line-height: 1.1;
    }
    .label {
      font: var(--mat-sys-title-medium);
    }
    .hint {
      color: var(--tone-muted);
      font: var(--mat-sys-body-small);
    }
  `,
})
export class KpiCard {
  readonly icon = input.required<string>();
  readonly label = input.required<string>();
  readonly value = input.required<string | number>();
  readonly hint = input<string>();
  readonly tone = input<KpiTone>('neutral');
  readonly staggerIndex = input(0);
}
