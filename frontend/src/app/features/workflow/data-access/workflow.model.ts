import { ClaimStatus } from '@shared/models/claim-status';
import { Money } from '@shared/models/money';

export interface HistoryEntry {
  id: string;
  fromStatus: ClaimStatus | null;
  toStatus: ClaimStatus;
  actorName: string;
  comment: string | null;
  occurredAt: string;
}

export interface Workflow {
  claimId: string;
  status: ClaimStatus;
  assigneeId: string | null;
  assigneeName: string | null;
  claimedAmount: Money;
  approvedAmount: Money | null;
  seniorApprovalThreshold: Money;
  availableTransitions: ClaimStatus[];
  history: HistoryEntry[];
}

export interface TransitionRequest {
  targetStatus: ClaimStatus;
  comment: string | null;
  approvedAmount: number | null;
}

/** How each transition is presented and which input it needs (mirrors the backend rules). */
export interface TransitionAction {
  label: string;
  icon: string;
  description: string;
  requiresComment: boolean;
  requiresAmount: boolean;
  destructive: boolean;
}

export const TRANSITION_ACTIONS: Partial<Record<ClaimStatus, TransitionAction>> = {
  IN_REVIEW: {
    label: 'Commencer l’examen',
    icon: 'play_arrow',
    description: 'Vous devenez le gestionnaire de ce sinistre.',
    requiresComment: false,
    requiresAmount: false,
    destructive: false,
  },
  ASSESSMENT: {
    label: 'Lancer l’expertise',
    icon: 'fact_check',
    description: 'Le sinistre est couvert ; les dommages sont ensuite évalués.',
    requiresComment: false,
    requiresAmount: false,
    destructive: false,
  },
  APPROVED: {
    label: 'Accepter',
    icon: 'verified',
    description: 'Acceptez le sinistre en indiquant le montant à verser.',
    requiresComment: false,
    requiresAmount: true,
    destructive: false,
  },
  REJECTED: {
    label: 'Refuser',
    icon: 'block',
    description: 'L’assuré verra le motif que vous saisissez.',
    requiresComment: true,
    requiresAmount: false,
    destructive: true,
  },
  PAID: {
    label: 'Marquer comme payé',
    icon: 'payments',
    description: 'Confirmez que le montant accordé a été versé.',
    requiresComment: false,
    requiresAmount: false,
    destructive: false,
  },
};

/** The regular path of a claim, shown as a journey. REJECTED is a side exit. */
export const HAPPY_PATH: readonly ClaimStatus[] = [
  'SUBMITTED',
  'IN_REVIEW',
  'ASSESSMENT',
  'APPROVED',
  'PAID',
];

export const COMMENT_MAX_LENGTH = 2000;
