import { formatHours } from './durations';

describe('formatHours', () => {
  it.each([
    [0.005, '< 1 min'],
    [0.5, '30 min'],
    [5.5, '5,5 h'],
    [36, '36,0 h'],
    [96, '4,0 jours'],
  ])('formats %s hours as %s', (hours, expected) => {
    expect(formatHours(hours)).toBe(expected);
  });
});
