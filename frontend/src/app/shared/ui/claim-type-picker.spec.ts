import { ChangeDetectionStrategy, Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { ClaimType } from '../models/claim-type';
import { ClaimTypePicker } from './claim-type-picker';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ClaimTypePicker, ReactiveFormsModule],
  template: `<app-claim-type-picker [formControl]="control" />`,
})
class HostComponent {
  readonly control = new FormControl<ClaimType | null>('FIRE');
}

describe('ClaimTypePicker', () => {
  function render() {
    const fixture = TestBed.createComponent(HostComponent);
    fixture.detectChanges();
    const tiles = Array.from(
      fixture.nativeElement.querySelectorAll(
        'button[role="radio"]',
      ) as NodeListOf<HTMLButtonElement>,
    );
    return { fixture, tiles };
  }

  it('shows one tile per claim type and marks the current value', () => {
    const { tiles } = render();

    expect(tiles).toHaveLength(7);
    const checked = tiles.filter((tile) => tile.getAttribute('aria-checked') === 'true');
    expect(checked.map((tile) => tile.textContent?.trim())).toEqual([
      'local_fire_departmentIncendie',
    ]);
  });

  it('writes the selected type into the form control', () => {
    const { fixture, tiles } = render();

    tiles.find((tile) => tile.textContent?.includes('Tempête'))?.click();

    expect(fixture.componentInstance.control.value).toBe('STORM');
    expect(fixture.componentInstance.control.touched).toBe(true);
  });

  it('cannot be changed while the control is disabled', () => {
    const { fixture, tiles } = render();
    fixture.componentInstance.control.disable();
    fixture.detectChanges();

    expect(tiles.every((tile) => tile.disabled)).toBe(true);
  });
});
