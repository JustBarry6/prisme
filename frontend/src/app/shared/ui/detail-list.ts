import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/**
 * Label / value pairs, used for read only data (claim overview, review step, analysis results).
 *
 * <app-detail-list>
 *   <app-detail-item label="Policy number">POL-12345678</app-detail-item>
 * </app-detail-list>
 */
@Component({
  selector: 'app-detail-list',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { role: 'list' },
  template: `<ng-content />`,
  styles: `
    :host {
      display: grid;
      gap: var(--space-4) var(--space-6);
      grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    }
  `,
})
export class DetailList {}

@Component({
  selector: 'app-detail-item',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { role: 'listitem', '[class.wide]': 'wide()' },
  template: `
    <span class="label">{{ label() }}</span>
    <span class="value"><ng-content /></span>
  `,
  styles: `
    :host {
      display: flex;
      flex-direction: column;
      gap: var(--space-1);
      min-width: 0;
    }
    :host(.wide) {
      grid-column: 1 / -1;
    }
    .label {
      color: var(--mat-sys-on-surface-variant);
      font: var(--mat-sys-label-medium);
      text-transform: uppercase;
      letter-spacing: 0.06em;
    }
    .value {
      font: var(--mat-sys-body-large);
      white-space: pre-line;
      overflow-wrap: anywhere;
    }
  `,
})
export class DetailItem {
  readonly label = input.required<string>();
  /** Spans the full width, for long texts. */
  readonly wide = input(false);
}
