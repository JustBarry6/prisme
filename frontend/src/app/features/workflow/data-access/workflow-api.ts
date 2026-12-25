import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { RUNTIME_CONFIG } from '@core/config/runtime-config';
import { TransitionRequest, Workflow } from './workflow.model';

/** HTTP access to the workflow of a claim. */
@Injectable({ providedIn: 'root' })
export class WorkflowApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(RUNTIME_CONFIG).apiBaseUrl;

  get(claimId: string): Observable<Workflow> {
    return this.http.get<Workflow>(`${this.baseUrl}/claims/${claimId}/workflow`);
  }

  transition(claimId: string, request: TransitionRequest): Observable<Workflow> {
    return this.http.post<Workflow>(`${this.baseUrl}/claims/${claimId}/transitions`, request);
  }
}
