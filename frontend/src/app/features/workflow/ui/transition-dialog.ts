import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import {
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIcon } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { ClaimStatus } from '@shared/models/claim-status';
import { MIN_MONEY_AMOUNT, Money } from '@shared/models/money';
import { MoneyPipe } from '@shared/ui/money.pipe';
import {
  COMMENT_MAX_LENGTH,
  TransitionAction,
  TransitionRequest,
} from '../data-access/workflow.model';

export interface TransitionDialogData {
  target: ClaimStatus;
  action: TransitionAction;
  claimedAmount: Money;
  seniorApprovalThreshold: Money;
  isSeniorHandler: boolean;
}

/** Confirms a transition and collects its input (reason or approved amount). */
@Component({
  selector: 'app-transition-dialog',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIcon,
    MoneyPipe,
  ],
  template: `
    <h2 mat-dialog-title>
      <mat-icon [class.destructive]="data.action.destructive">{{ data.action.icon }}</mat-icon>
      {{ data.action.label }}
    </h2>
    <form mat-dialog-content [formGroup]="form" (ngSubmit)="confirm()" id="transition-form">
      <p class="description">{{ data.action.description }}</p>
      @if (data.action.requiresAmount) {
        <mat-form-field class="full-width">
          <mat-label>Montant accordé</mat-label>
          <input matInput type="number" formControlName="approvedAmount" required cdkFocusInitial />
          <span matTextSuffix>{{ data.claimedAmount.currency }}</span>
          <mat-hint>Réclamé : {{ data.claimedAmount | money }}</mat-hint>
          <mat-error>Saisissez un montant entre 0,01 et le montant réclamé</mat-error>
        </mat-form-field>
        @if (!data.isSeniorHandler) {
          <p class="note">
            <mat-icon aria-hidden="true">info</mat-icon>
            Au-delà de {{ data.seniorApprovalThreshold | money }}, l’accord d’un gestionnaire senior
            est requis.
          </p>
        }
      }
      <mat-form-field class="full-width">
        <mat-label>{{
          data.action.requiresComment ? 'Motif' : 'Commentaire (facultatif)'
        }}</mat-label>
        <textarea
          matInput
          formControlName="comment"
          rows="4"
          [maxlength]="commentMaxLength"
        ></textarea>
        <mat-error>Le motif est obligatoire</mat-error>
      </mat-form-field>
    </form>
    <div mat-dialog-actions align="end">
      <button mat-button [mat-dialog-close]="undefined" type="button">Annuler</button>
      <button
        mat-flat-button
        type="submit"
        form="transition-form"
        [class.destructive]="data.action.destructive"
      >
        {{ data.action.label }}
      </button>
    </div>
  `,
  styles: `
    h2 {
      display: flex;
      align-items: center;
      gap: var(--space-2);
    }
    mat-icon.destructive {
      color: var(--mat-sys-error);
    }
    button.destructive {
      --mat-button-filled-container-color: var(--mat-sys-error);
      --mat-button-filled-label-text-color: var(--mat-sys-on-error);
    }
    .description {
      margin-top: 0;
      color: var(--mat-sys-on-surface-variant);
    }
    .note {
      display: flex;
      align-items: center;
      gap: var(--space-2);
      margin: 0 0 var(--space-4);
      color: var(--mat-sys-on-surface-variant);
      font: var(--mat-sys-body-small);
    }
  `,
})
export class TransitionDialog {
  protected readonly data = inject<TransitionDialogData>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<TransitionDialog, TransitionRequest>);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly commentMaxLength = COMMENT_MAX_LENGTH;

  protected readonly form = this.fb.group({
    comment: ['', this.commentValidators()],
    approvedAmount: this.fb.control<number | null>(
      this.data.action.requiresAmount ? this.data.claimedAmount.amount : null,
      this.amountValidators(),
    ),
  });

  protected confirm(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    this.dialogRef.close({
      targetStatus: this.data.target,
      comment: value.comment.trim() || null,
      approvedAmount: this.data.action.requiresAmount ? value.approvedAmount : null,
    });
  }

  private commentValidators(): ValidatorFn[] {
    const validators = [Validators.maxLength(COMMENT_MAX_LENGTH)];
    return this.data.action.requiresComment
      ? [...validators, Validators.required, Validators.pattern(/\S/)]
      : validators;
  }

  private amountValidators(): ValidatorFn[] {
    return this.data.action.requiresAmount
      ? [
          Validators.required,
          Validators.min(MIN_MONEY_AMOUNT),
          Validators.max(this.data.claimedAmount.amount),
        ]
      : [];
  }
}
