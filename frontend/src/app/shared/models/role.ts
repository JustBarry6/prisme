/** Platform roles, identical to the realm roles in Keycloak and the Role enum of the backend. */
export const ROLES = ['CUSTOMER', 'HANDLER', 'SENIOR_HANDLER', 'ADMIN'] as const;

export type Role = (typeof ROLES)[number];

export const ROLE_LABELS: Record<Role, string> = {
  CUSTOMER: 'Assuré',
  HANDLER: 'Gestionnaire',
  SENIOR_HANDLER: 'Gestionnaire senior',
  ADMIN: 'Administrateur',
};
