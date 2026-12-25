import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { RUNTIME_CONFIG } from '@core/config/runtime-config';

export interface ClaimDocument {
  id: string;
  fileName: string;
  contentType: string;
  sizeBytes: number;
  uploadedAt: string;
}

/** HTTP access to the documents of a claim. */
@Injectable({ providedIn: 'root' })
export class DocumentsApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(RUNTIME_CONFIG).apiBaseUrl;

  list(claimId: string): Observable<ClaimDocument[]> {
    return this.http.get<ClaimDocument[]>(`${this.baseUrl}/claims/${claimId}/documents`);
  }

  upload(claimId: string, file: File): Observable<ClaimDocument> {
    const body = new FormData();
    body.append('file', file, file.name);
    return this.http.post<ClaimDocument>(`${this.baseUrl}/claims/${claimId}/documents`, body);
  }

  /** Downloads through HttpClient, so the request carries the access token. */
  content(documentId: string): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/documents/${documentId}/content`, {
      responseType: 'blob',
    });
  }
}
