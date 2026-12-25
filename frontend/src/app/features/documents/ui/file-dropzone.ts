import { ChangeDetectionStrategy, Component, computed, input, output, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { FileSizePipe } from '@shared/ui/file-size.pipe';

/** Drop area for files; also opens the file browser on click or keyboard. */
@Component({
  selector: 'app-file-dropzone',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatButtonModule, MatIcon, FileSizePipe],
  host: {
    '[class.dragging]': 'dragging()',
    '[class.disabled]': 'disabled()',
    '(dragover)': 'onDragOver($event)',
    '(dragleave)': 'dragging.set(false)',
    '(drop)': 'onDrop($event)',
  },
  template: `
    <input
      #fileInput
      type="file"
      multiple
      hidden
      [accept]="acceptAttribute()"
      (change)="onSelect(fileInput)"
    />
    <span class="icon" aria-hidden="true"><mat-icon>cloud_upload</mat-icon></span>
    <p class="title">Glissez-déposez vos fichiers ici</p>
    <p class="hint">PDF, PNG ou JPEG, {{ maxFileSizeBytes() | fileSize }} maximum par fichier</p>
    <button mat-stroked-button type="button" [disabled]="disabled()" (click)="fileInput.click()">
      Choisir des fichiers
    </button>
  `,
  styles: `
    :host {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: var(--space-2);
      padding: var(--space-8) var(--space-4);
      border: 2px dashed var(--mat-sys-outline-variant);
      border-radius: var(--radius-lg);
      background: var(--mat-sys-surface-container-low);
      text-align: center;
      transition:
        border-color var(--motion-short) var(--motion-standard),
        background-color var(--motion-short) var(--motion-standard),
        transform var(--motion-short) var(--motion-standard);
    }
    :host(.dragging) {
      border-color: var(--mat-sys-primary);
      background: var(--mat-sys-primary-container);
      transform: scale(1.01);
    }
    :host(.disabled) {
      opacity: 0.6;
    }
    .icon {
      display: grid;
      place-items: center;
      width: 56px;
      height: 56px;
      border-radius: var(--radius-pill);
      background: var(--mat-sys-primary-container);
      color: var(--mat-sys-on-primary-container);
      transition: transform var(--motion-medium) var(--motion-emphasized-decelerate);
    }
    :host(.dragging) .icon {
      transform: translateY(-4px) scale(1.1);
    }
    p {
      margin: 0;
    }
    .title {
      font: var(--mat-sys-title-medium);
    }
    .hint {
      color: var(--mat-sys-on-surface-variant);
      font: var(--mat-sys-body-small);
      margin-bottom: var(--space-2);
    }
  `,
})
export class FileDropzone {
  readonly acceptedContentTypes = input.required<string[]>();
  readonly maxFileSizeBytes = input.required<number>();
  readonly disabled = input(false);
  readonly filesSelected = output<File[]>();

  protected readonly dragging = signal(false);
  protected readonly acceptAttribute = computed(() => this.acceptedContentTypes().join(','));

  protected onDragOver(event: DragEvent): void {
    event.preventDefault();
    if (!this.disabled()) {
      this.dragging.set(true);
    }
  }

  protected onDrop(event: DragEvent): void {
    event.preventDefault();
    this.dragging.set(false);
    if (!this.disabled() && event.dataTransfer) {
      this.emit(Array.from(event.dataTransfer.files));
    }
  }

  protected onSelect(input: HTMLInputElement): void {
    this.emit(Array.from(input.files ?? []));
    input.value = '';
  }

  private emit(files: File[]): void {
    if (files.length > 0) {
      this.filesSelected.emit(files);
    }
  }
}
