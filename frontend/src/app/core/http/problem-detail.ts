import { HttpErrorResponse } from '@angular/common/http';

/** RFC 9457 error response returned by the backend. */
export interface ProblemDetail {
  title?: string;
  status?: number;
  detail?: string;
  code?: string;
  errors?: Record<string, string>;
}

const FALLBACK_MESSAGE = 'Une erreur est survenue. Veuillez réessayer.';
const OFFLINE_MESSAGE = 'Le serveur est injoignable. Vérifiez votre connexion.';

export function problemMessage(error: HttpErrorResponse): string {
  if (error.status === 0) {
    return OFFLINE_MESSAGE;
  }
  const problem = error.error as ProblemDetail | null;
  return problem?.detail ?? problem?.title ?? FALLBACK_MESSAGE;
}
