export const CLAIM_STATUSES = [
  'SUBMITTED',
  'IN_REVIEW',
  'ASSESSMENT',
  'APPROVED',
  'REJECTED',
  'PAID',
] as const;

export type ClaimStatus = (typeof CLAIM_STATUSES)[number];

export const CLAIM_STATUS_LABELS: Record<ClaimStatus, string> = {
  SUBMITTED: 'Déclaré',
  IN_REVIEW: 'En examen',
  ASSESSMENT: 'En expertise',
  APPROVED: 'Accepté',
  REJECTED: 'Refusé',
  PAID: 'Payé',
};

/** Name of the design token with the color of a status (see styles/_tokens.scss). */
export function statusColorToken(status: ClaimStatus): string {
  return `--status-${status.toLowerCase().replaceAll('_', '-')}`;
}
