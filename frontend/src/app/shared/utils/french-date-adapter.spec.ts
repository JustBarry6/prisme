import { TestBed } from '@angular/core/testing';
import { FrenchDateAdapter } from './french-date-adapter';

describe('FrenchDateAdapter', () => {
  let adapter: FrenchDateAdapter;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [FrenchDateAdapter] });
    adapter = TestBed.inject(FrenchDateAdapter);
  });

  it('reads typed dates as day/month/year', () => {
    expect(adapter.parse('03/12/2026')).toEqual(new Date(2026, 11, 3));
  });

  it.each(['31/02/2026', '12/25/2026', 'demain'])('rejects %s', (text) => {
    const date = adapter.parse(text);
    expect(date && adapter.isValid(date)).toBe(false);
  });

  it('treats an empty input as no date', () => {
    expect(adapter.parse(' ')).toBeNull();
  });
});
