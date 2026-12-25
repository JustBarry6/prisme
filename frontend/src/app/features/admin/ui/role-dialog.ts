import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatRadioModule } from '@angular/material/radio';
import { ROLES, Role } from '@shared/models/role';
import { RoleLabelPipe } from '@shared/ui/label.pipes';

export interface RoleDialogData {
  name: string;
  role: Role;
}

const ROLE_DESCRIPTIONS: Record<Role, string> = {
  CUSTOMER: 'Déclare des sinistres et suit leur avancement.',
  HANDLER: 'Traite les sinistres.',
  SENIOR_HANDLER: 'Traite les sinistres et accorde les montants élevés.',
  ADMIN: 'Gère les comptes et consulte le tableau de bord.',
};

/** Selects the new role of a user; closes with the role, or with nothing when cancelled. */
@Component({
  selector: 'app-role-dialog',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatDialogModule, MatButtonModule, MatRadioModule, RoleLabelPipe],
  template: `
    <h2 mat-dialog-title>Changer le rôle de {{ data.name }}</h2>
    <div mat-dialog-content>
      <mat-radio-group
        [value]="selected()"
        (change)="selected.set($event.value)"
        aria-label="Nouveau rôle"
      >
        @for (role of roles; track role) {
          <mat-radio-button [value]="role">
            <span class="label">{{ role | roleLabel }}</span>
            <span class="description">{{ descriptions[role] }}</span>
          </mat-radio-button>
        }
      </mat-radio-group>
      <p class="hint">
        La personne sera déconnectée et retrouvera son nouvel accès en se reconnectant.
      </p>
    </div>
    <div mat-dialog-actions align="end">
      <button mat-button [mat-dialog-close]="undefined">Annuler</button>
      <button mat-flat-button [mat-dialog-close]="selected()" [disabled]="selected() === data.role">
        Changer le rôle
      </button>
    </div>
  `,
  styles: `
    mat-radio-group {
      display: flex;
      flex-direction: column;
      gap: var(--space-2);
    }
    .label,
    .description {
      display: block;
    }
    .label {
      font: var(--mat-sys-title-small);
    }
    .description,
    .hint {
      color: var(--mat-sys-on-surface-variant);
      font: var(--mat-sys-body-small);
    }
    .hint {
      margin: var(--space-4) 0 0;
    }
  `,
})
export class RoleDialog {
  protected readonly data = inject<RoleDialogData>(MAT_DIALOG_DATA);
  protected readonly roles = ROLES;
  protected readonly descriptions = ROLE_DESCRIPTIONS;
  protected readonly selected = signal<Role>(this.data.role);
}
