import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { MatIcon } from '@angular/material/icon';

/**
 * Surface for a section of a page: optional icon and title, projected actions and content.
 * The standard container of every page in the application.
 */
@Component({
  selector: 'app-section-card',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatIcon],
  host: { class: 'enter-rise', '[style.--stagger-index]': 'staggerIndex()' },
  template: `
    @if (title()) {
      <header>
        @if (icon()) {
          <span class="icon" aria-hidden="true"
            ><mat-icon>{{ icon() }}</mat-icon></span
          >
        }
        <div class="heading">
          <h2>{{ title() }}</h2>
          @if (subtitle()) {
            <p>{{ subtitle() }}</p>
          }
        </div>
        <div class="actions"><ng-content select="[sectionActions]" /></div>
      </header>
    }
    <ng-content />
  `,
  styles: `
    :host {
      display: block;
      padding: var(--space-6);
      border-radius: var(--radius-lg);
      background: var(--mat-sys-surface);
      border: 1px solid var(--mat-sys-outline-variant);
      box-shadow: var(--shadow-rest);
    }
    header {
      display: flex;
      align-items: center;
      gap: var(--space-3);
      margin-bottom: var(--space-5);
    }
    .icon {
      display: grid;
      place-items: center;
      width: 40px;
      height: 40px;
      border-radius: var(--radius-md);
      background: var(--mat-sys-primary-container);
      color: var(--mat-sys-on-primary-container);
    }
    .heading {
      flex: 1;
    }
    h2 {
      margin: 0;
      font: var(--mat-sys-title-medium);
    }
    p {
      margin: var(--space-1) 0 0;
      color: var(--mat-sys-on-surface-variant);
      font: var(--mat-sys-body-small);
    }
    .actions {
      display: flex;
      gap: var(--space-2);
    }
  `,
})
export class SectionCard {
  readonly title = input<string>();
  readonly subtitle = input<string>();
  readonly icon = input<string>();
  /** Position in a group of cards, used to stagger their enter animation. */
  readonly staggerIndex = input(0);
}
