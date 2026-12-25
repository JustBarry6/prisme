import { Injectable, inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';

const SUCCESS_DURATION_MS = 4000;
const ERROR_DURATION_MS = 8000;
const DISMISS_LABEL = 'Fermer';

/** Short, non blocking messages at the bottom of the screen. */
@Injectable({ providedIn: 'root' })
export class Notifier {
  private readonly snackBar = inject(MatSnackBar);

  success(message: string): void {
    this.snackBar.open(message, DISMISS_LABEL, { duration: SUCCESS_DURATION_MS });
  }

  error(message: string): void {
    this.snackBar.open(message, DISMISS_LABEL, {
      duration: ERROR_DURATION_MS,
      panelClass: 'error-snackbar',
      politeness: 'assertive',
    });
  }
}
