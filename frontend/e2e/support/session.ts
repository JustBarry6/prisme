import { Page, expect } from '@playwright/test';

/** Demo users imported with the Keycloak realm (infra/keycloak). */
export const USERS = {
  customer: 'claire.fontaine',
  handler: 'julien.mercier',
  senior: 'nadia.belkacem',
  admin: 'abdoulaye.barry',
} as const;

/** Login round trip: Keycloak redirect, token exchange and loading of the user profile. */
const LOGIN_TIMEOUT_MS = 20_000;

export type DemoUser = keyof typeof USERS;

function demoPassword(): string {
  const password = process.env['DEMO_USER_PASSWORD'];
  if (!password) {
    throw new Error('DEMO_USER_PASSWORD must be set to run the end-to-end tests');
  }
  return password;
}

/** Signs in through the Keycloak login page and waits until the application shell is shown. */
export async function signIn(page: Page, user: DemoUser, path = '/'): Promise<void> {
  await page.goto(path);
  await page.locator('#username').fill(USERS[user]);
  await page.locator('#password').fill(demoPassword());
  await page.locator('#kc-login').click();
  await expect(page.getByRole('navigation', { name: 'Navigation principale' })).toBeVisible({
    timeout: LOGIN_TIMEOUT_MS,
  });
}

export async function signOut(page: Page): Promise<void> {
  await page.getByRole('button', { name: 'Menu utilisateur' }).click();
  await page.getByRole('menuitem', { name: 'Se déconnecter' }).click();
  await expect(page.locator('#username')).toBeVisible();
}
