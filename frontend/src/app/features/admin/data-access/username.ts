/** Same rule as the backend: lower case letters without accents, digits, dots, dashes and underscores. */
export const USERNAME_PATTERN = /^[a-z0-9]+([._-][a-z0-9]+)*$/;

/** Suggests "prenom.nom" for a person, for example "helene.le-goff" for Hélène Le Goff. */
export function suggestUsername(firstName: string, lastName: string): string {
  return [firstName, lastName].map(normalize).filter(Boolean).join('.');
}

function normalize(name: string): string {
  return name
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '')
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-|-$/g, '');
}
