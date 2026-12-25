import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { Role } from '@shared/models/role';
import { RUNTIME_CONFIG } from '../config/runtime-config';

export interface User {
  id: string;
  username: string;
  displayName: string;
  roles: Role[];
}

/**
 * The authenticated user as seen by the backend (GET /me). The backend is the single source of truth for roles.
 */
@Injectable({ providedIn: 'root' })
export class CurrentUser {
  private readonly http = inject(HttpClient);
  private readonly config = inject(RUNTIME_CONFIG);

  private readonly state = signal<User | null>(null);
  readonly user = this.state.asReadonly();
  readonly displayName = computed(() => this.state()?.displayName ?? '');

  async load(): Promise<void> {
    this.state.set(await firstValueFrom(this.http.get<User>(`${this.config.apiBaseUrl}/me`)));
  }

  hasAnyRole(roles: readonly Role[]): boolean {
    const user = this.state();
    return user !== null && roles.some((role) => user.roles.includes(role));
  }
}
