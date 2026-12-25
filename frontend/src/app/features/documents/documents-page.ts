import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, input, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { concatMap, finalize, from } from 'rxjs';
import { RUNTIME_CONFIG } from '@core/config/runtime-config';
import { Notifier } from '@core/notifications/notifier';
import { EmptyState } from '@shared/ui/empty-state';
import { FileSizePipe } from '@shared/ui/file-size.pipe';
import { LoadingState } from '@shared/ui/loading-state';
import { SectionCard } from '@shared/ui/section-card';
import { ClaimDocument, DocumentsApi } from './data-access/documents-api';
import { FileDropzone } from './ui/file-dropzone';

const CONTENT_TYPE_ICONS: Record<string, string> = {
  'application/pdf': 'picture_as_pdf',
  'image/png': 'image',
  'image/jpeg': 'image',
};
const DEFAULT_DOCUMENT_ICON = 'description';

/** Documents tab: upload and download of the files attached to a claim. */
@Component({
  selector: 'app-documents-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    MatButtonModule,
    MatIcon,
    MatProgressBarModule,
    MatTooltipModule,
    DatePipe,
    FileSizePipe,
    SectionCard,
    EmptyState,
    LoadingState,
    FileDropzone,
  ],
  templateUrl: './documents-page.html',
  styleUrl: './documents-page.scss',
})
export class DocumentsPage {
  private readonly documentsApi = inject(DocumentsApi);
  private readonly notifier = inject(Notifier);
  protected readonly limits = inject(RUNTIME_CONFIG).documents;

  /** Bound from the :claimId parameter of the parent route. */
  readonly claimId = input.required<string>();

  protected readonly uploading = signal<string | null>(null);
  protected readonly documents = rxResource({
    params: () => this.claimId(),
    stream: ({ params }) => this.documentsApi.list(params),
  });

  protected icon(document: ClaimDocument): string {
    return CONTENT_TYPE_ICONS[document.contentType] ?? DEFAULT_DOCUMENT_ICON;
  }

  /** Uploads one file after the other, rejecting files that obviously exceed the limits beforehand. */
  protected upload(files: File[]): void {
    const accepted = files.filter((file) => this.isAcceptable(file));
    from(accepted)
      .pipe(
        concatMap((file) => {
          this.uploading.set(file.name);
          return this.documentsApi.upload(this.claimId(), file);
        }),
        finalize(() => this.uploading.set(null)),
      )
      .subscribe((document) => {
        this.documents.update((documents) => [...(documents ?? []), document]);
        this.notifier.success(`${document.fileName} ajouté`);
      });
  }

  protected download(document: ClaimDocument): void {
    this.documentsApi.content(document.id).subscribe((blob) => {
      const url = URL.createObjectURL(blob);
      const link = Object.assign(window.document.createElement('a'), {
        href: url,
        download: document.fileName,
      });
      link.click();
      URL.revokeObjectURL(url);
    });
  }

  private isAcceptable(file: File): boolean {
    if (!this.limits.acceptedContentTypes.includes(file.type)) {
      this.notifier.error(`${file.name} : seuls les fichiers PDF, PNG et JPEG sont acceptés`);
      return false;
    }
    if (file.size > this.limits.maxFileSizeBytes) {
      this.notifier.error(`${file.name} est trop volumineux`);
      return false;
    }
    return true;
  }
}
