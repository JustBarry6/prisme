import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';

export interface ConfirmDialogData {
  title: string;
  message: string;
  action: string;
}

/** Asks for a confirmation; closes with true when the action is confirmed. */
@Component({
  selector: 'app-confirm-dialog',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatDialogModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>{{ data.title }}</h2>
    <p mat-dialog-content>{{ data.message }}</p>
    <div mat-dialog-actions align="end">
      <button mat-button [mat-dialog-close]="undefined">Annuler</button>
      <button mat-flat-button [mat-dialog-close]="true">{{ data.action }}</button>
    </div>
  `,
})
export class ConfirmDialog {
  protected readonly data = inject<ConfirmDialogData>(MAT_DIALOG_DATA);
}
