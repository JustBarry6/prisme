import { USERNAME_PATTERN, suggestUsername } from './username';

describe('suggestUsername', () => {
  it.each([
    ['Hélène', 'Le Goff', 'helene.le-goff'],
    ['Jean-François', "D'Arc", 'jean-francois.d-arc'],
    [' Zoé ', '', 'zoe'],
    ['', '', ''],
  ])('turns "%s" "%s" into "%s"', (firstName, lastName, expected) => {
    const username = suggestUsername(firstName, lastName);

    expect(username).toBe(expected);
    if (username) {
      expect(username).toMatch(USERNAME_PATTERN);
    }
  });
});
