import { ClaimStatus } from '@shared/models/claim-status';
import { ClaimType } from '@shared/models/claim-type';
import { Money } from '@shared/models/money';

/** Same format as the PolicyNumber value object of the backend. */
export const POLICY_NUMBER_PATTERN = /^[A-Z]{2,5}-\d{6,10}$/;
export const COUNTRY_CODE_PATTERN = /^[A-Z]{2}$/;
export const DESCRIPTION_MAX_LENGTH = 4000;
export { MIN_MONEY_AMOUNT as MIN_CLAIM_AMOUNT } from '@shared/models/money';

export interface IncidentLocation {
  street: string | null;
  postalCode: string;
  city: string;
  country: string;
}

export interface Claim {
  id: string;
  claimNumber: string;
  policyNumber: string;
  type: ClaimType;
  confirmedCategory: ClaimType | null;
  status: ClaimStatus;
  incidentDate: string;
  submittedAt: string;
  description: string;
  location: IncidentLocation;
  claimedAmount: Money;
}

export interface ClaimSummary {
  id: string;
  claimNumber: string;
  type: ClaimType;
  status: ClaimStatus;
  incidentDate: string;
  submittedAt: string;
  claimedAmount: Money;
}

export interface SubmitClaimRequest {
  policyNumber: string;
  type: ClaimType;
  incidentDate: string;
  location: IncidentLocation;
  description: string;
  claimedAmount: number;
}

/** Filters of the handler claim list; null means "no filter". */
export interface ClaimFilter {
  status: ClaimStatus | null;
  type: ClaimType | null;
  submittedFrom: string | null;
  submittedTo: string | null;
  minAmount: number | null;
  maxAmount: number | null;
}

export const EMPTY_CLAIM_FILTER: ClaimFilter = {
  status: null,
  type: null,
  submittedFrom: null,
  submittedTo: null,
  minAmount: null,
  maxAmount: null,
};
