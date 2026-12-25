import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/** Title row of a page; actions (buttons) are projected to the right. */
@Component({
  selector: 'app-page-header',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { class: 'enter-fade' },
  template: `
    <div class="text">
      @if (eyebrow()) {
        <span class="eyebrow">{{ eyebrow() }}</span>
      }
      <h1>{{ title() }}</h1>
      @if (subtitle()) {
        <p>{{ subtitle() }}</p>
      }
    </div>
    <div class="actions"><ng-content /></div>
  `,
  styles: `
    :host {
      display: flex;
      align-items: flex-end;
      gap: var(--space-4);
      flex-wrap: wrap;
      margin-bottom: var(--space-8);
    }
    .text {
      flex: 1;
      min-width: 0;
    }
    .eyebrow {
      color: var(--mat-sys-primary);
      font: var(--mat-sys-label-large);
      letter-spacing: 0.04em;
    }
    h1 {
      margin: 0;
      font: var(--mat-sys-headline-large);
    }
    p {
      margin: var(--space-1) 0 0;
      color: var(--mat-sys-on-surface-variant);
      font: var(--mat-sys-body-large);
    }
    .actions {
      display: flex;
      gap: var(--space-2);
      flex-wrap: wrap;
    }
  `,
})
export class PageHeader {
  readonly title = input.required<string>();
  readonly subtitle = input<string>();
  /** Small label above the title, for example the claim number. */
  readonly eyebrow = input<string>();
}
