export interface Money {
  amount: number;
  currency: string;
}

/** Smallest positive amount accepted by the API (one cent). */
export const MIN_MONEY_AMOUNT = 0.01;
