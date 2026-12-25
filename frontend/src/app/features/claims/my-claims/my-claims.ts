import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { DEFAULT_PAGE_SIZE, PageRequest } from '@shared/models/page';
import { PageHeader } from '@shared/ui/page-header';
import { SectionCard } from '@shared/ui/section-card';
import { ClaimsApi } from '../data-access/claims-api';
import { ClaimTable } from '../ui/claim-table';

/** The customer's own claims and their current status. */
@Component({
  selector: 'app-my-claims',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatButtonModule, MatIcon, RouterLink, PageHeader, SectionCard, ClaimTable],
  template: `
    <app-page-header
      icon="folder_shared"
      title="Mes sinistres"
      subtitle="Suivez l’avancement de vos sinistres et ajoutez des documents."
    >
      <a mat-flat-button routerLink="/claims/new">
        <mat-icon>add</mat-icon>
        Déclarer un sinistre
      </a>
    </app-page-header>

    <app-section-card>
      <app-claim-table
        [page]="claims.value()"
        [pageRequest]="pageRequest()"
        [loading]="claims.isLoading()"
        emptyMessage="Vous n’avez encore déclaré aucun sinistre."
        (pageRequestChange)="pageRequest.set($event)"
      />
    </app-section-card>
  `,
})
export class MyClaims {
  private readonly claimsApi = inject(ClaimsApi);

  protected readonly pageRequest = signal<PageRequest>({
    page: 0,
    size: DEFAULT_PAGE_SIZE,
    sort: 'submittedAt',
    direction: 'desc',
  });

  protected readonly claims = rxResource({
    params: () => this.pageRequest(),
    stream: ({ params }) => this.claimsApi.ownClaims(params),
  });
}
