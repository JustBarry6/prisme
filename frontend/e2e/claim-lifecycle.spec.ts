import { Page, expect, test } from '@playwright/test';
import { signIn, signOut } from './support/session';

const DAYS_BEFORE_TODAY = 2;

function incidentDate(): string {
  const date = new Date();
  date.setDate(date.getDate() - DAYS_BEFORE_TODAY);
  return `${date.getDate()}/${date.getMonth() + 1}/${date.getFullYear()}`;
}

/** The stepper keeps all steps in the DOM; only the active step's button is visible. */
async function nextStep(page: Page): Promise<void> {
  const next = page.getByRole('button', { name: 'Suivant' }).filter({ visible: true });
  // While a step collapses, the button of the previous step is briefly still visible
  await expect(next).toHaveCount(1);
  await next.click();
}

async function reportClaim(page: Page, amount: string): Promise<string> {
  await page.getByRole('link', { name: 'Déclarer un sinistre' }).first().click();

  await page.getByLabel('Numéro de contrat').fill('POL-12345678');
  await page.getByRole('radio', { name: 'Dégât des eaux' }).click();
  await nextStep(page);

  await page.getByLabel('Date du sinistre').fill(incidentDate());
  await page.getByLabel('Code postal').fill('75001');
  await page.getByLabel('Ville').fill('Paris');
  await nextStep(page);

  await page
    .getByLabel('Que s’est-il passé ?')
    .fill('Une canalisation a cédé dans la cuisine et a inondé le sol.');
  await page.getByLabel('Montant estimé des dommages').fill(amount);
  await nextStep(page);

  await page.getByRole('button', { name: 'Envoyer la déclaration' }).click();
  await expect(page).toHaveURL(/\/claims\/[0-9a-f-]+\/documents$/);
  const match = page.url().match(/\/claims\/([0-9a-f-]+)\//);
  if (!match) {
    throw new Error('Claim id not found in the URL');
  }
  return match[1];
}

async function transition(page: Page, action: string, fill?: { label: string; value: string }) {
  await page.getByRole('button', { name: action }).click();
  const dialog = page.getByRole('dialog');
  if (fill) {
    await dialog.getByLabel(fill.label).fill(fill.value);
  }
  await dialog.getByRole('button', { name: action }).click();
  await expect(dialog).toBeHidden();
}

test('a claim is reported by a customer and processed until it is paid', async ({ page }) => {
  await signIn(page, 'customer');
  const claimId = await reportClaim(page, '2500');
  await signOut(page);

  await signIn(page, 'handler', `/claims/${claimId}/workflow`);
  await transition(page, 'Commencer l’examen');
  await transition(page, 'Lancer l’expertise');
  await transition(page, 'Accepter', { label: 'Montant accordé', value: '2000' });
  await transition(page, 'Marquer comme payé');
  await expect(page.getByRole('listitem').filter({ hasText: 'Payé' }).first()).toBeVisible();
  await signOut(page);

  await signIn(page, 'customer', `/claims/${claimId}/workflow`);
  await expect(page.locator('app-status-chip').first()).toHaveText(/Payé/);
});

test('a rejection requires a reason', async ({ page }) => {
  await signIn(page, 'customer');
  const claimId = await reportClaim(page, '800');
  await signOut(page);

  await signIn(page, 'handler', `/claims/${claimId}/workflow`);
  await transition(page, 'Commencer l’examen');
  await page.getByRole('button', { name: 'Refuser' }).click();
  const dialog = page.getByRole('dialog');
  await dialog.getByRole('button', { name: 'Refuser' }).click();
  await expect(dialog.getByText('Le motif est obligatoire')).toBeVisible();

  await dialog.getByLabel('Motif').fill('Le contrat ne couvre pas ces dommages.');
  await dialog.getByRole('button', { name: 'Refuser' }).click();
  await expect(page.getByText('Le contrat ne couvre pas ces dommages.')).toBeVisible();
});

test('cancelling a transition sends nothing', async ({ page }) => {
  await signIn(page, 'customer');
  const claimId = await reportClaim(page, '300');
  await signOut(page);

  let requests = 0;
  page.on('request', (request) => {
    requests += request.method() === 'POST' && request.url().endsWith('/transitions') ? 1 : 0;
  });
  await signIn(page, 'handler', `/claims/${claimId}/workflow`);
  await page.getByRole('button', { name: 'Commencer l’examen' }).click();
  await page.getByRole('dialog').getByRole('button', { name: 'Annuler' }).click();
  await expect(page.getByRole('dialog')).toHaveCount(0);
  await expect(page.locator('app-status-chip').first()).toHaveText(/Déclaré/);
  expect(requests).toBe(0);
});

test('approvals above the threshold are reserved for senior handlers', async ({ page }) => {
  await signIn(page, 'customer');
  const claimId = await reportClaim(page, '25000');
  await signOut(page);

  await signIn(page, 'handler', `/claims/${claimId}/workflow`);
  await transition(page, 'Commencer l’examen');
  await transition(page, 'Lancer l’expertise');
  await transition(page, 'Accepter', { label: 'Montant accordé', value: '20000' });
  await expect(page.getByText(/l’accord d’un gestionnaire senior est requis/)).toBeVisible();
  await page.keyboard.press('Escape');
  await signOut(page);

  await signIn(page, 'senior', `/claims/${claimId}/workflow`);
  await transition(page, 'Accepter', { label: 'Montant accordé', value: '20000' });
  await expect(page.locator('app-status-chip').first()).toHaveText(/Accepté/);
});
