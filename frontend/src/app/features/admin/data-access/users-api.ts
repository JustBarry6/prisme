import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { RUNTIME_CONFIG } from '@core/config/runtime-config';
import { Role } from '@shared/models/role';

export interface UserAccount {
  id: string;
  username: string;
  firstName: string | null;
  lastName: string | null;
  email: string | null;
  enabled: boolean;
  roles: Role[];
}

/** HTTP access to the user directory (administrators only). */
@Injectable({ providedIn: 'root' })
export class UsersApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(RUNTIME_CONFIG).apiBaseUrl;

  list(): Observable<UserAccount[]> {
    return this.http.get<UserAccount[]>(`${this.baseUrl}/admin/users`);
  }
}
