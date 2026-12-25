import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { RUNTIME_CONFIG } from '@core/config/runtime-config';
import { Page, PageRequest } from '@shared/models/page';
import { toHttpParams, toPageParams } from '@shared/utils/http-params';
import { Claim, ClaimFilter, ClaimSummary, SubmitClaimRequest } from './claim.model';

/** HTTP access to the claims resource. */
@Injectable({ providedIn: 'root' })
export class ClaimsApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(RUNTIME_CONFIG).apiBaseUrl;

  submit(request: SubmitClaimRequest): Observable<Claim> {
    return this.http.post<Claim>(`${this.baseUrl}/claims`, request);
  }

  search(filter: ClaimFilter, pageRequest: PageRequest): Observable<Page<ClaimSummary>> {
    return this.http.get<Page<ClaimSummary>>(`${this.baseUrl}/claims`, {
      params: toHttpParams({ ...filter, ...toPageParams(pageRequest) }),
    });
  }

  ownClaims(pageRequest: PageRequest): Observable<Page<ClaimSummary>> {
    return this.http.get<Page<ClaimSummary>>(`${this.baseUrl}/my/claims`, {
      params: toHttpParams(toPageParams(pageRequest)),
    });
  }

  get(claimId: string): Observable<Claim> {
    return this.http.get<Claim>(`${this.baseUrl}/claims/${claimId}`);
  }
}
