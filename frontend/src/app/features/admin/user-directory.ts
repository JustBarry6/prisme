import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatIcon } from '@angular/material/icon';
import { ROLES, Role } from '@shared/models/role';
import { EmptyState } from '@shared/ui/empty-state';
import { RoleLabelPipe } from '@shared/ui/label.pipes';
import { LoadingState } from '@shared/ui/loading-state';
import { PageHeader } from '@shared/ui/page-header';
import { SectionCard } from '@shared/ui/section-card';
import { UserAccount, UsersApi } from './data-access/users-api';

/** Read only directory of all platform users and their roles; accounts are managed in Keycloak. */
@Component({
  selector: 'app-user-directory',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    MatButtonToggleModule,
    MatIcon,
    RoleLabelPipe,
    PageHeader,
    SectionCard,
    EmptyState,
    LoadingState,
  ],
  template: `
    <app-page-header
      icon="group"
      title="Utilisateurs"
      subtitle="Les comptes et les rôles sont gérés dans Keycloak ; cette page est en lecture seule."
    />

    <app-section-card>
      <mat-button-toggle-group
        sectionActions
        [value]="roleFilter()"
        (change)="roleFilter.set($event.value)"
        aria-label="Filtrer par rôle"
        hideSingleSelectionIndicator
      >
        <mat-button-toggle [value]="null">Tous</mat-button-toggle>
        @for (role of roles; track role) {
          <mat-button-toggle [value]="role">{{ role | roleLabel }}</mat-button-toggle>
        }
      </mat-button-toggle-group>

      @if (users.value(); as list) {
        @if (visibleUsers().length === 0) {
          <app-empty-state icon="person_off" message="Aucun utilisateur avec ce rôle." />
        } @else {
          <ul class="grid-auto users">
            @for (user of visibleUsers(); track user.id; let index = $index) {
              <li class="user interactive enter-scale" [style.--stagger-index]="index">
                <span class="avatar" aria-hidden="true">{{ initials(user) }}</span>
                <div class="identity">
                  <span class="name">{{ fullName(user) }}</span>
                  <span class="username">{{ user.username }}</span>
                  @if (user.email) {
                    <span class="email">{{ user.email }}</span>
                  }
                  <span class="roles">
                    @for (role of user.roles; track role) {
                      <span class="role">{{ role | roleLabel }}</span>
                    }
                    @if (!user.enabled) {
                      <span class="role disabled">
                        <mat-icon aria-hidden="true">block</mat-icon>
                        Désactivé
                      </span>
                    }
                  </span>
                </div>
              </li>
            }
          </ul>
        }
      } @else if (users.isLoading()) {
        <app-loading-state [lines]="4" />
      }
    </app-section-card>
  `,
  styles: `
    mat-button-toggle-group {
      flex-wrap: wrap;
    }
    .users {
      margin: var(--space-4) 0 0;
      padding: 0;
      list-style: none;
    }
    .user {
      display: flex;
      gap: var(--space-3);
      padding: var(--space-4);
      border: 1px solid var(--mat-sys-outline-variant);
      border-radius: var(--radius-md);
      background: var(--mat-sys-surface);
    }
    .avatar {
      display: grid;
      place-items: center;
      width: 44px;
      height: 44px;
      flex-shrink: 0;
      border-radius: var(--radius-pill);
      background: linear-gradient(135deg, var(--mat-sys-primary), var(--mat-sys-tertiary));
      color: var(--mat-sys-on-primary);
      font: var(--mat-sys-title-small);
    }
    .identity {
      display: flex;
      flex-direction: column;
      min-width: 0;
    }
    .name {
      font: var(--mat-sys-title-small);
    }
    .username,
    .email {
      color: var(--mat-sys-on-surface-variant);
      font: var(--mat-sys-body-small);
      overflow-wrap: anywhere;
    }
    .roles {
      display: flex;
      flex-wrap: wrap;
      gap: var(--space-1);
      margin-top: var(--space-2);
    }
    .role {
      display: inline-flex;
      align-items: center;
      gap: var(--space-1);
      padding: 2px var(--space-2);
      border-radius: var(--radius-pill);
      background: var(--mat-sys-secondary-container);
      color: var(--mat-sys-on-secondary-container);
      font: var(--mat-sys-label-small);
    }
    .role.disabled {
      background: var(--mat-sys-error-container);
      color: var(--mat-sys-on-error-container);
    }
    .role mat-icon {
      font-size: 14px;
      width: 14px;
      height: 14px;
    }
  `,
})
export class UserDirectory {
  private readonly usersApi = inject(UsersApi);

  protected readonly roles = ROLES;
  protected readonly roleFilter = signal<Role | null>(null);
  protected readonly users = rxResource({ stream: () => this.usersApi.list() });

  protected readonly visibleUsers = computed(() => {
    const role = this.roleFilter();
    const users = this.users.value() ?? [];
    return role ? users.filter((user) => user.roles.includes(role)) : users;
  });

  protected fullName(user: UserAccount): string {
    return [user.firstName, user.lastName].filter(Boolean).join(' ') || user.username;
  }

  protected initials(user: UserAccount): string {
    return this.fullName(user)
      .split(' ')
      .map((part) => part.charAt(0).toUpperCase())
      .slice(0, 2)
      .join('');
  }
}
