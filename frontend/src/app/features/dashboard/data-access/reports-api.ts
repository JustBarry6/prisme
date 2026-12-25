import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { RUNTIME_CONFIG } from '@core/config/runtime-config';
import { ClaimStatus } from '@shared/models/claim-status';
import { ClaimType } from '@shared/models/claim-type';

export interface ReportSummary {
  totalClaims: number;
  openClaims: number;
  /** Null as long as no claim has been closed. */
  averageProcessingHours: number | null;
  claimsByStatus: Record<ClaimStatus, number>;
  claimsByType: Record<ClaimType, number>;
}

/** HTTP access to the reporting key figures. */
@Injectable({ providedIn: 'root' })
export class ReportsApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(RUNTIME_CONFIG).apiBaseUrl;

  summary(): Observable<ReportSummary> {
    return this.http.get<ReportSummary>(`${this.baseUrl}/reports/summary`);
  }
}
