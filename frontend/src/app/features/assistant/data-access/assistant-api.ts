import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { RUNTIME_CONFIG } from '@core/config/runtime-config';
import { ClaimType } from '@shared/models/claim-type';

export type AnalysisStatus = 'PENDING' | 'COMPLETED' | 'FAILED' | 'ACCEPTED' | 'DISMISSED';

export interface ClaimAnalysis {
  id: string;
  claimId: string;
  status: AnalysisStatus;
  summary: string | null;
  extractedIncidentDate: string | null;
  extractedAmount: number | null;
  extractedDamageType: string | null;
  suggestedCategory: ClaimType | null;
  acceptedCategory: ClaimType | null;
  modelName: string | null;
  failureReason: string | null;
  requestedAt: string;
  completedAt: string | null;
}

/** HTTP access to the assistant analyses of a claim. */
@Injectable({ providedIn: 'root' })
export class AssistantApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(RUNTIME_CONFIG).apiBaseUrl;

  request(claimId: string): Observable<ClaimAnalysis> {
    return this.http.post<ClaimAnalysis>(`${this.baseUrl}/claims/${claimId}/analyses`, null);
  }

  /** The latest analysis, or null when the claim has never been analysed (HTTP 204). */
  latest(claimId: string): Observable<ClaimAnalysis | null> {
    return this.http
      .get<ClaimAnalysis>(`${this.baseUrl}/claims/${claimId}/analyses/latest`, {
        observe: 'response',
      })
      .pipe(map((response) => response.body));
  }

  accept(analysisId: string, category: ClaimType): Observable<ClaimAnalysis> {
    return this.http.post<ClaimAnalysis>(`${this.baseUrl}/analyses/${analysisId}/accept`, {
      category,
    });
  }

  dismiss(analysisId: string): Observable<ClaimAnalysis> {
    return this.http.post<ClaimAnalysis>(`${this.baseUrl}/analyses/${analysisId}/dismiss`, null);
  }
}
