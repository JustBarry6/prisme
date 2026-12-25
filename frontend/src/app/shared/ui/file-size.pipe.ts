import { DecimalPipe } from '@angular/common';
import { LOCALE_ID, Pipe, PipeTransform, inject } from '@angular/core';

const UNITS = ['o', 'Ko', 'Mo', 'Go'] as const;
const UNIT_STEP = 1024;

/** Human readable file size, for example 2,4 Mo. */
@Pipe({ name: 'fileSize' })
export class FileSizePipe implements PipeTransform {
  private readonly decimal = new DecimalPipe(inject(LOCALE_ID));

  transform(bytes: number): string {
    let value = bytes;
    let unit = 0;
    while (value >= UNIT_STEP && unit < UNITS.length - 1) {
      value /= UNIT_STEP;
      unit++;
    }
    const digits = unit === 0 ? '1.0-0' : '1.0-1';
    return `${this.decimal.transform(value, digits)} ${UNITS[unit]}`;
  }
}
