export const CLAIM_TYPES = [
  'WATER_DAMAGE',
  'CAR_ACCIDENT',
  'THEFT',
  'FIRE',
  'STORM',
  'LIABILITY',
  'OTHER',
] as const;

export type ClaimType = (typeof CLAIM_TYPES)[number];

export const CLAIM_TYPE_LABELS: Record<ClaimType, string> = {
  WATER_DAMAGE: 'Dégât des eaux',
  CAR_ACCIDENT: 'Accident auto',
  THEFT: 'Vol',
  FIRE: 'Incendie',
  STORM: 'Tempête',
  LIABILITY: 'Responsabilité civile',
  OTHER: 'Autre',
};

/** Material Symbols icon per claim type, used wherever a type is shown visually. */
export const CLAIM_TYPE_ICONS: Record<ClaimType, string> = {
  WATER_DAMAGE: 'water_drop',
  CAR_ACCIDENT: 'directions_car',
  THEFT: 'lock_open',
  FIRE: 'local_fire_department',
  STORM: 'thunderstorm',
  LIABILITY: 'gavel',
  OTHER: 'category',
};
