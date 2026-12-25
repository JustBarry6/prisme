import { formatCurrency, getCurrencySymbol } from '@angular/common';
import { LOCALE_ID, Pipe, PipeTransform, inject } from '@angular/core';
import { Money } from '../models/money';

/** Formats a Money value of the API in its own currency and the application locale. */
@Pipe({ name: 'money' })
export class MoneyPipe implements PipeTransform {
  private readonly locale = inject(LOCALE_ID);

  transform(money: Money | null | undefined): string {
    if (!money) {
      return '';
    }
    const symbol = getCurrencySymbol(money.currency, 'narrow', this.locale);
    return formatCurrency(money.amount, this.locale, symbol, money.currency);
  }
}
