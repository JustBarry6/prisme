import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { finalize } from 'rxjs';
import { ROLES, Role } from '@shared/models/role';
import { RoleLabelPipe } from '@shared/ui/label.pipes';
import { USERNAME_PATTERN, suggestUsername } from '../data-access/username';
import { UsersApi } from '../data-access/users-api';
import { PasswordDialogData } from './password-dialog';

/**
 * Creates an account. The dialog sends the request itself and stays open when it fails, so a username that is
 * already taken can be corrected without typing everything again.
 */
@Component({
  selector: 'app-create-user-dialog',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    RoleLabelPipe,
  ],
  template: `
    <h2 mat-dialog-title>Créer un compte</h2>
    <form mat-dialog-content [formGroup]="form" (ngSubmit)="create()" id="create-user-form">
      <div class="form-row">
        <mat-form-field>
          <mat-label>Prénom</mat-label>
          <input matInput formControlName="firstName" maxlength="100" (input)="updateUsername()" />
          <mat-error>Le prénom est obligatoire</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Nom</mat-label>
          <input matInput formControlName="lastName" maxlength="100" (input)="updateUsername()" />
          <mat-error>Le nom est obligatoire</mat-error>
        </mat-form-field>
      </div>
      <mat-form-field class="full-width">
        <mat-label>Identifiant</mat-label>
        <input matInput formControlName="username" maxlength="50" autocomplete="off" />
        <mat-hint>Sert à se connecter</mat-hint>
        <mat-error
          >Au moins 3 caractères : minuscules sans accent, chiffres, points, tirets</mat-error
        >
      </mat-form-field>
      <mat-form-field class="full-width">
        <mat-label>Adresse e-mail</mat-label>
        <input matInput type="email" formControlName="email" maxlength="254" autocomplete="off" />
        <mat-error>Saisissez une adresse e-mail valide</mat-error>
      </mat-form-field>
      <mat-form-field class="full-width">
        <mat-label>Rôle</mat-label>
        <mat-select formControlName="role">
          @for (role of roles; track role) {
            <mat-option [value]="role">{{ role | roleLabel }}</mat-option>
          }
        </mat-select>
      </mat-form-field>
    </form>
    <div mat-dialog-actions align="end">
      <button mat-button [mat-dialog-close]="undefined" type="button">Annuler</button>
      <button mat-flat-button type="submit" form="create-user-form" [disabled]="saving()">
        Créer le compte
      </button>
    </div>
  `,
  styles: `
    form {
      padding-top: var(--space-2);
    }
  `,
})
export class CreateUserDialog {
  private readonly usersApi = inject(UsersApi);
  private readonly dialogRef = inject(MatDialogRef<CreateUserDialog, PasswordDialogData>);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly roles = ROLES;
  protected readonly saving = signal(false);

  protected readonly form = this.fb.group({
    firstName: ['', [Validators.required, Validators.pattern(/\S/)]],
    lastName: ['', [Validators.required, Validators.pattern(/\S/)]],
    username: [
      '',
      [Validators.required, Validators.minLength(3), Validators.pattern(USERNAME_PATTERN)],
    ],
    email: ['', [Validators.required, Validators.email]],
    role: this.fb.control<Role>('CUSTOMER'),
  });

  /** Follows the name until the administrator types a username. */
  protected updateUsername(): void {
    const { username, firstName, lastName } = this.form.controls;
    if (username.pristine) {
      username.setValue(suggestUsername(firstName.value, lastName.value));
    }
  }

  protected create(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    const user = {
      ...value,
      firstName: value.firstName.trim(),
      lastName: value.lastName.trim(),
    };
    this.saving.set(true);
    this.usersApi
      .create(user)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: ({ temporaryPassword }) =>
          this.dialogRef.close({
            title: 'Compte créé',
            username: user.username,
            temporaryPassword,
          }),
        // The error interceptor already shows the message
        error: () => undefined,
      });
  }
}
