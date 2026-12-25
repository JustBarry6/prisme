import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { MatIcon } from '@angular/material/icon';

export type KpiTone = 'primary' | 'secondary' | 'tertiary' | 'neutral';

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
      display: flex;
      flex-direction: column;
      gap: var(--space-1);
      padding: var(--space-5);
      border-radius: var(--radius-lg);
      background: var(--mat-sys-surface);
      border: 1px solid var(--mat-sys-outline-variant);
      box-shadow: var(--shadow-rest);
      --tone-container: var(--mat-sys-primary-container);
      --tone-on-container: var(--mat-sys-on-primary-container);
    }
    :host([data-tone='secondary']) {
      --tone-container: var(--mat-sys-secondary-container);
      --tone-on-container: var(--mat-sys-on-secondary-container);
    }
    :host([data-tone='tertiary']) {
      --tone-container: var(--mat-sys-tertiary-container);
      --tone-on-container: var(--mat-sys-on-tertiary-container);
    }
    :host([data-tone='neutral']) {
      --tone-container: var(--mat-sys-surface-container-highest);
      --tone-on-container: var(--mat-sys-on-surface);
    }
    .icon {
      display: grid;
      place-items: center;
      width: 40px;
      height: 40px;
      margin-bottom: var(--space-2);
      border-radius: var(--radius-md);
      background: var(--tone-container);
      color: var(--tone-on-container);
    }
    .value {
      font: var(--mat-sys-display-small);
      line-height: 1.1;
    }
    .label {
      font: var(--mat-sys-title-small);
    }
    .hint {
      color: var(--mat-sys-on-surface-variant);
      font: var(--mat-sys-body-small);
    }
  `,
})
export class KpiCard {
  readonly icon = input.required<string>();
  readonly label = input.required<string>();
  readonly value = input.required<string | number>();
  readonly hint = input<string>();
  readonly tone = input<KpiTone>('primary');
  readonly staggerIndex = input(0);
}
