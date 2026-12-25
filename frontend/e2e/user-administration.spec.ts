import { Page, expect, test } from '@playwright/test';
import { signIn, signOut } from './support/session';

const NEW_PASSWORD = 'Mot-de-passe-de-test-1';

async function submitLogin(page: Page, username: string, password: string): Promise<void> {
  await page.locator('#username').fill(username);
  await page.locator('#password').fill(password);
  await page.locator('#kc-login').click();
}

async function openAccountMenu(page: Page, name: string, action: string): Promise<void> {
  await page.getByRole('button', { name: `Gérer le compte de ${name}` }).click();
  await page.getByRole('menuitem', { name: action }).click();
}

test('an administrator manages an account from creation to deactivation', async ({ page }) => {
  // Names are unique, so the test can be repeated against the same installation
  const lastName = `Essai${Date.now()}`;
  const name = `Élodie ${lastName}`;
  const username = `elodie.${lastName.toLowerCase()}`;
  const account = page.getByRole('listitem').filter({ hasText: name });

  await signIn(page, 'admin', '/admin/users');
  await page.getByRole('button', { name: 'Créer un compte' }).click();
  const dialog = page.getByRole('dialog');
  await dialog.getByLabel('Prénom').fill('Élodie');
  await dialog.getByLabel('Nom', { exact: true }).fill(lastName);
  await expect(dialog.getByLabel('Identifiant')).toHaveValue(username);
  await dialog.getByLabel('Adresse e-mail').fill(`${username}@example.com`);
  await dialog.getByRole('button', { name: 'Créer le compte' }).click();
  await expect(dialog.getByRole('heading', { name: 'Compte créé' })).toBeVisible();
  const temporaryPassword = await dialog.locator('.password').innerText();
  await dialog.getByRole('button', { name: 'Terminé' }).click();
  await expect(account).toContainText('Assuré');

  await openAccountMenu(page, name, 'Changer le rôle');
  await dialog.getByRole('radio', { name: /^Gestionnaire Traite/ }).check();
  await dialog.getByRole('button', { name: 'Changer le rôle' }).click();
  await expect(account).toContainText('Gestionnaire');
  await signOut(page);

  // The temporary password only allows choosing an own password
  await submitLogin(page, username, temporaryPassword);
  await page.locator('#password-new').fill(NEW_PASSWORD);
  await page.locator('#password-confirm').fill(NEW_PASSWORD);
  await page.locator('#kc-form-buttons [type=submit], [type=submit]').first().click();
  await expect(page).toHaveURL(/\/claims$/);
  await signOut(page);

  await signIn(page, 'admin', '/admin/users');
  await openAccountMenu(page, name, 'Désactiver le compte');
  await dialog.getByRole('button', { name: 'Désactiver' }).click();
  await expect(account).toContainText('Désactivé');
  await signOut(page);

  await submitLogin(page, username, NEW_PASSWORD);
  await expect(page.locator('#username')).toBeVisible();
  await expect(page.getByRole('navigation', { name: 'Navigation principale' })).toHaveCount(0);
});

test('cancelling a dialog changes nothing', async ({ page }) => {
  await signIn(page, 'admin', '/admin/users');
  const dialog = page.getByRole('dialog');
  await page.getByRole('button', { name: 'Créer un compte' }).click();
  await dialog.getByRole('button', { name: 'Annuler' }).click();
  await expect(dialog).toHaveCount(0);

  await openAccountMenu(page, 'Karim Haddad', 'Désactiver le compte');
  await dialog.getByRole('button', { name: 'Annuler' }).click();
  await expect(dialog).toHaveCount(0);
  await expect(page.getByRole('listitem').filter({ hasText: 'Karim Haddad' })).not.toContainText(
    'Désactivé',
  );
});

test('administrators cannot change their own account', async ({ page }) => {
  await signIn(page, 'admin', '/admin/users');
  await expect(page.getByText('Vous', { exact: true })).toBeVisible();
  await expect(
    page.getByRole('button', { name: 'Gérer le compte de Abdoulaye Barry' }),
  ).toHaveCount(0);
});
