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

export interface NewUser {
  username: string;
  firstName: string;
  lastName: string;
  email: string;
  role: Role;
}

/** Shown to the administrator once; the user has to replace it at the next login. */
export interface IssuedPassword {
  userId: string;
  temporaryPassword: string;
}

/** HTTP access to the user accounts (administrators only). */
@Injectable({ providedIn: 'root' })
export class UsersApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(RUNTIME_CONFIG).apiBaseUrl;

  list(): Observable<UserAccount[]> {
    return this.http.get<UserAccount[]>(`${this.baseUrl}/admin/users`);
  }

  create(user: NewUser): Observable<IssuedPassword> {
    return this.http.post<IssuedPassword>(`${this.baseUrl}/admin/users`, user);
  }

  changeRole(userId: string, role: Role): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/admin/users/${userId}/role`, { role });
  }

  setEnabled(userId: string, enabled: boolean): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/admin/users/${userId}/enabled`, { enabled });
  }

  resetPassword(userId: string): Observable<IssuedPassword> {
    return this.http.post<IssuedPassword>(
      `${this.baseUrl}/admin/users/${userId}/password-reset`,
      null,
    );
  }
}
