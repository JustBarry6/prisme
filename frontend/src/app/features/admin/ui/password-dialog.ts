import { CdkCopyToClipboard } from '@angular/cdk/clipboard';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatIcon } from '@angular/material/icon';

export interface PasswordDialogData {
  title: string;
  username: string;
  temporaryPassword: string;
}

/** Shows a temporary password once; it cannot be displayed again. */
@Component({
  selector: 'app-password-dialog',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CdkCopyToClipboard, MatDialogModule, MatButtonModule, MatIcon],
  template: `
    <h2 mat-dialog-title>{{ data.title }}</h2>
    <div mat-dialog-content>
      <p>
        Transmettez ce mot de passe provisoire à la personne concernée. Il ne sera plus affiché, et
        elle devra en choisir un nouveau à sa prochaine connexion.
      </p>
      <dl>
        <dt>Identifiant</dt>
        <dd>{{ data.username }}</dd>
        <dt>Mot de passe provisoire</dt>
        <dd class="password">{{ data.temporaryPassword }}</dd>
      </dl>
    </div>
    <div mat-dialog-actions align="end">
      <button
        mat-button
        [cdkCopyToClipboard]="data.temporaryPassword"
        (cdkCopyToClipboardCopied)="copied.set($event)"
      >
        <mat-icon>{{ copied() ? 'check' : 'content_copy' }}</mat-icon>
        <span aria-live="polite">{{ copied() ? 'Copié' : 'Copier le mot de passe' }}</span>
      </button>
      <button mat-flat-button mat-dialog-close>Terminé</button>
    </div>
  `,
  styles: `
    p {
      margin-top: 0;
    }
    dl {
      margin: 0;
      padding: var(--space-4);
      border-radius: var(--radius-md);
      background: var(--mat-sys-surface-container);
    }
    dt {
      color: var(--mat-sys-on-surface-variant);
      font: var(--mat-sys-label-medium);
    }
    dd {
      margin: 0;
      color: var(--mat-sys-on-surface);
      font: var(--mat-sys-title-medium);
    }
    dd + dt {
      margin-top: var(--space-3);
    }
    .password {
      font-family: monospace;
      user-select: all;
    }
  `,
})
export class PasswordDialog {
  protected readonly data = inject<PasswordDialogData>(MAT_DIALOG_DATA);
  protected readonly copied = signal(false);
}
