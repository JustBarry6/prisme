import { ChangeDetectionStrategy, Component } from '@angular/core';

/** Brand mark: a prism that splits light into the status colors. Drawn for dark backgrounds, sized by the parent. */
@Component({
  selector: 'app-prism-logo',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { 'aria-hidden': 'true' },
  template: `
    <svg viewBox="0 0 40 28">
      <path d="M20.6 10.6 40 5v6.5l-17.3 2.8Z" fill="#7fa8ff" />
      <path d="m22.7 14.3 17.3-2.8V18l-15.2-.1Z" fill="#4fd0b0" />
      <path d="M24.8 17.9 40 18v6.5l-13.1-3Z" fill="#ff8d87" />
      <path d="M16 2.5 5 22.5h11Z" fill="#fff" />
      <path d="m16 2.5 11.4 20H16Z" fill="#b9b0f2" />
    </svg>
  `,
  styles: `
    :host,
    svg {
      display: block;
    }
  `,
})
export class PrismLogo {}
