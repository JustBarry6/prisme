import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { MatIcon } from '@angular/material/icon';

/** Placeholder shown when a list or section has no content; actions can be projected below the message. */
@Component({
  selector: 'app-empty-state',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatIcon],
  host: { class: 'enter-scale' },
  template: `
    <span class="illustration" aria-hidden="true"
      ><mat-icon>{{ icon() }}</mat-icon></span
    >
    <p>{{ message() }}</p>
    <ng-content />
  `,
  styles: `
    :host {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: var(--space-3);
      padding: var(--space-12) var(--space-4);
      color: var(--mat-sys-on-surface-variant);
      text-align: center;
    }
    .illustration {
      display: grid;
      place-items: center;
      width: 72px;
      height: 72px;
      border-radius: var(--radius-pill);
      background: var(--mat-sys-surface-container-high);
      color: var(--mat-sys-primary);
    }
    .illustration mat-icon {
      font-size: 36px;
      width: 36px;
      height: 36px;
    }
    p {
      margin: 0;
      max-width: 420px;
      font: var(--mat-sys-body-large);
    }
  `,
})
export class EmptyState {
  readonly message = input.required<string>();
  readonly icon = input('inbox');
}
