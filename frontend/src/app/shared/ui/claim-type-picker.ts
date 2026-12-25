import { ChangeDetectionStrategy, Component, forwardRef, signal } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { MatIcon } from '@angular/material/icon';
import { CLAIM_TYPE_ICONS, CLAIM_TYPE_LABELS, CLAIM_TYPES, ClaimType } from '../models/claim-type';

/**
 * Visual selection of a claim type as a grid of tiles. Works as a form control (ControlValueAccessor), so it can be
 * used with formControlName like any Material input.
 */
@Component({
  selector: 'app-claim-type-picker',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatIcon],
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => ClaimTypePicker),
      multi: true,
    },
  ],
  host: { role: 'radiogroup' },
  template: `
    @for (type of types; track type; let index = $index) {
      <button
        type="button"
        role="radio"
        class="tile enter-scale"
        [style.--stagger-index]="index"
        [attr.aria-checked]="value() === type"
        [class.selected]="value() === type"
        [disabled]="disabled()"
        (click)="select(type)"
        (blur)="onTouched()"
      >
        <mat-icon aria-hidden="true">{{ icons[type] }}</mat-icon>
        <span>{{ labels[type] }}</span>
      </button>
    }
  `,
  styles: `
    :host {
      display: grid;
      gap: var(--space-3);
      grid-template-columns: repeat(auto-fill, minmax(132px, 1fr));
    }
    .tile {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: var(--space-2);
      padding: var(--space-4) var(--space-2);
      border: 1px solid var(--mat-sys-outline-variant);
      border-radius: var(--radius-lg);
      background: var(--mat-sys-surface);
      color: var(--mat-sys-on-surface);
      font: var(--mat-sys-label-large);
      cursor: pointer;
      transition:
        transform var(--motion-short) var(--motion-standard),
        border-color var(--motion-short) var(--motion-standard),
        background-color var(--motion-short) var(--motion-standard);
    }
    .tile:hover:not(:disabled) {
      transform: translateY(-2px);
      border-color: var(--mat-sys-primary);
    }
    .tile:focus-visible {
      outline: 2px solid var(--mat-sys-primary);
      outline-offset: 2px;
    }
    .tile mat-icon {
      color: var(--mat-sys-primary);
      transition: transform var(--motion-medium) var(--motion-emphasized-decelerate);
    }
    .tile.selected {
      border-color: var(--mat-sys-primary);
      background: var(--mat-sys-primary-container);
      color: var(--mat-sys-on-primary-container);
    }
    .tile.selected mat-icon {
      transform: scale(1.2);
    }
    .tile:disabled {
      cursor: default;
      opacity: 0.6;
    }
  `,
})
export class ClaimTypePicker implements ControlValueAccessor {
  protected readonly types = CLAIM_TYPES;
  protected readonly icons = CLAIM_TYPE_ICONS;
  protected readonly labels = CLAIM_TYPE_LABELS;

  protected readonly value = signal<ClaimType | null>(null);
  protected readonly disabled = signal(false);

  private onChange: (value: ClaimType) => void = () => undefined;
  protected onTouched: () => void = () => undefined;

  protected select(type: ClaimType): void {
    this.value.set(type);
    this.onChange(type);
    this.onTouched();
  }

  writeValue(value: ClaimType | null): void {
    this.value.set(value);
  }

  registerOnChange(onChange: (value: ClaimType) => void): void {
    this.onChange = onChange;
  }

  registerOnTouched(onTouched: () => void): void {
    this.onTouched = onTouched;
  }

  setDisabledState(disabled: boolean): void {
    this.disabled.set(disabled);
  }
}
