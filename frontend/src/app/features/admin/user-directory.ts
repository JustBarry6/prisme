import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatDialog } from '@angular/material/dialog';
import { MatIcon } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { Observable, filter, switchMap } from 'rxjs';
import { CurrentUser } from '@core/auth/current-user';
import { Notifier } from '@core/notifications/notifier';
import { ROLES, ROLE_LABELS, Role } from '@shared/models/role';
import { EmptyState } from '@shared/ui/empty-state';
import { RoleLabelPipe } from '@shared/ui/label.pipes';
import { LoadingState } from '@shared/ui/loading-state';
import { PageHeader } from '@shared/ui/page-header';
import { SectionCard } from '@shared/ui/section-card';
import { UserAccount, UsersApi } from './data-access/users-api';
import { ConfirmDialog, ConfirmDialogData } from './ui/confirm-dialog';
import { CreateUserDialog } from './ui/create-user-dialog';
import { PasswordDialog, PasswordDialogData } from './ui/password-dialog';
import { RoleDialog, RoleDialogData } from './ui/role-dialog';

const DIALOG_WIDTH = '520px';

/** Directory of all platform users, where the administrator creates and manages their accounts. */
@Component({
  selector: 'app-user-directory',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    MatButtonModule,
    MatButtonToggleModule,
    MatIcon,
    MatMenuModule,
    RoleLabelPipe,
    PageHeader,
    SectionCard,
    EmptyState,
    LoadingState,
  ],
  template: `
    <app-page-header
      title="Utilisateurs"
      subtitle="Créez les comptes, choisissez les rôles et gérez les accès à PRISME."
    >
      <button mat-flat-button (click)="create()">
        <mat-icon>person_add</mat-icon>
        Créer un compte
      </button>
    </app-page-header>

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
                @if (isSelf(user)) {
                  <span class="self">Vous</span>
                } @else {
                  <button
                    mat-icon-button
                    [matMenuTriggerFor]="actions"
                    [attr.aria-label]="'Gérer le compte de ' + fullName(user)"
                  >
                    <mat-icon>more_vert</mat-icon>
                  </button>
                  <mat-menu #actions="matMenu">
                    <button mat-menu-item (click)="changeRole(user)">
                      <mat-icon>badge</mat-icon>
                      <span>Changer le rôle</span>
                    </button>
                    <button mat-menu-item (click)="resetPassword(user)">
                      <mat-icon>lock_reset</mat-icon>
                      <span>Réinitialiser le mot de passe</span>
                    </button>
                    @if (user.enabled) {
                      <button mat-menu-item (click)="disable(user)">
                        <mat-icon>block</mat-icon>
                        <span>Désactiver le compte</span>
                      </button>
                    } @else {
                      <button mat-menu-item (click)="enable(user)">
                        <mat-icon>check_circle</mat-icon>
                        <span>Réactiver le compte</span>
                      </button>
                    }
                  </mat-menu>
                }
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
      grid-template-columns: repeat(auto-fill, minmax(min(290px, 100%), 1fr));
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
      background: var(--mat-sys-primary);
      color: var(--mat-sys-on-primary);
      font: var(--mat-sys-title-small);
    }
    .identity {
      flex: 1;
      display: flex;
      flex-direction: column;
      min-width: 0;
    }
    .user button {
      margin: calc(-1 * var(--space-2)) calc(-1 * var(--space-3)) 0 0;
    }
    .self {
      color: var(--mat-sys-on-surface-variant);
      font: var(--mat-sys-label-medium);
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
  private readonly currentUser = inject(CurrentUser);
  private readonly dialog = inject(MatDialog);
  private readonly notifier = inject(Notifier);

  protected readonly roles = ROLES;
  protected readonly roleFilter = signal<Role | null>(null);
  protected readonly users = rxResource({ stream: () => this.usersApi.list() });

  protected readonly visibleUsers = computed(() => {
    const role = this.roleFilter();
    const users = this.users.value() ?? [];
    return role ? users.filter((user) => user.roles.includes(role)) : users;
  });

  /** The backend refuses changes to the own account, so no actions are offered. */
  protected isSelf(user: UserAccount): boolean {
    return user.id === this.currentUser.user()?.id;
  }

  protected create(): void {
    this.dialog
      .open<CreateUserDialog, void, PasswordDialogData>(CreateUserDialog, { width: DIALOG_WIDTH })
      .afterClosed()
      .pipe(filter((created) => created !== undefined))
      .subscribe((created) => {
        this.users.reload();
        this.showPassword(created);
      });
  }

  protected changeRole(user: UserAccount): void {
    this.dialog
      .open<RoleDialog, RoleDialogData, Role>(RoleDialog, {
        data: { name: this.fullName(user), role: user.roles[0] },
        width: DIALOG_WIDTH,
      })
      .afterClosed()
      .subscribe((role) => {
        if (role) {
          this.apply(
            this.usersApi.changeRole(user.id, role),
            `Nouveau rôle de ${this.fullName(user)} : ${ROLE_LABELS[role]}`,
          );
        }
      });
  }

  protected resetPassword(user: UserAccount): void {
    this.confirm({
      title: 'Réinitialiser le mot de passe ?',
      message: `Le mot de passe actuel de ${this.fullName(user)} ne fonctionnera plus et ses sessions seront fermées.`,
      action: 'Réinitialiser',
    })
      .pipe(switchMap(() => this.usersApi.resetPassword(user.id)))
      .subscribe(({ temporaryPassword }) =>
        this.showPassword({
          title: 'Mot de passe réinitialisé',
          username: user.username,
          temporaryPassword,
        }),
      );
  }

  protected disable(user: UserAccount): void {
    this.confirm({
      title: 'Désactiver ce compte ?',
      message: `${this.fullName(user)} n’aura plus accès à PRISME. Ses sinistres et son historique sont conservés.`,
      action: 'Désactiver',
    }).subscribe(() =>
      this.apply(
        this.usersApi.setEnabled(user.id, false),
        `Compte désactivé : ${this.fullName(user)}`,
      ),
    );
  }

  protected enable(user: UserAccount): void {
    this.apply(this.usersApi.setEnabled(user.id, true), `Compte réactivé : ${this.fullName(user)}`);
  }

  private apply(change: Observable<void>, message: string): void {
    change.subscribe(() => {
      this.users.reload();
      this.notifier.success(message);
    });
  }

  private confirm(data: ConfirmDialogData): Observable<true> {
    return this.dialog
      .open<ConfirmDialog, ConfirmDialogData, true>(ConfirmDialog, { data, width: DIALOG_WIDTH })
      .afterClosed()
      .pipe(filter((confirmed) => confirmed === true));
  }

  private showPassword(data: PasswordDialogData): void {
    this.dialog.open(PasswordDialog, { data, width: DIALOG_WIDTH, disableClose: true });
  }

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
