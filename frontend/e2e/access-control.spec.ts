import { expect, test } from '@playwright/test';
import { signIn } from './support/session';

const FIRST_DIRECTORY_LOAD_TIMEOUT_MS = 20_000;

test('every role starts on its own page and only sees its navigation', async ({ page }) => {
  await signIn(page, 'customer');
  await expect(page).toHaveURL(/\/my-claims$/);
  const navigation = page.getByRole('navigation', { name: 'Navigation principale' });
  await expect(navigation.getByRole('link', { name: 'Sinistres', exact: true })).toHaveCount(0);

  await page.goto('/claims');
  await expect(page).toHaveURL(/\/my-claims$/);
});

test('administrators see the user directory', async ({ page }) => {
  await signIn(page, 'admin');
  await expect(page).toHaveURL(/\/dashboard$/);

  await page.getByRole('link', { name: 'Utilisateurs' }).click();
  // The first directory request of a fresh backend also obtains a client credentials token from Keycloak
  await expect(page.getByText('claire.fontaine', { exact: true })).toBeVisible({
    timeout: FIRST_DIRECTORY_LOAD_TIMEOUT_MS,
  });
  await expect(page.getByText('nadia.belkacem', { exact: true })).toBeVisible();
});
