import { Injectable } from '@angular/core';
import { NativeDateAdapter } from '@angular/material/core';

const FRENCH_DATE_PATTERN = /^(\d{1,2})[/.-](\d{1,2})[/.-](\d{4})$/;
const MONDAY = 1;

/** Reads typed dates as day/month/year; the native adapter only understands the American order. */
@Injectable()
export class FrenchDateAdapter extends NativeDateAdapter {
  override parse(value: unknown): Date | null {
    if (typeof value !== 'string') {
      return super.parse(value);
    }
    const text = value.trim();
    if (!text) {
      return null;
    }
    const match = FRENCH_DATE_PATTERN.exec(text);
    if (!match) {
      return this.invalid();
    }
    const [day, month, year] = match.slice(1).map(Number);
    const date = new Date(year, month - 1, day);
    // Date silently moves 31/02 to March, such input is rejected
    return date.getMonth() === month - 1 && date.getDate() === day ? date : this.invalid();
  }

  override getFirstDayOfWeek(): number {
    return MONDAY;
  }
}
