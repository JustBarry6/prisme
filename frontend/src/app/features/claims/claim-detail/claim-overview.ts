import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { ClaimTypeBadge } from '@shared/ui/claim-type-badge';
import { DetailItem, DetailList } from '@shared/ui/detail-list';
import { LoadingState } from '@shared/ui/loading-state';
import { MoneyPipe } from '@shared/ui/money.pipe';
import { SectionCard } from '@shared/ui/section-card';
import { StatusChip } from '@shared/ui/status-chip';
import { ClaimDetailStore } from './claim-detail-store';

/** Overview tab: the data the customer reported. */
@Component({
  selector: 'app-claim-overview',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    SectionCard,
    DetailList,
    DetailItem,
    LoadingState,
    StatusChip,
    ClaimTypeBadge,
    MoneyPipe,
    DatePipe,
  ],
  template: `
    @if (store.claim.value(); as claim) {
      <div class="stack">
        <app-section-card icon="info" title="Détails du sinistre">
          <app-detail-list>
            <app-detail-item label="Statut"
              ><app-status-chip [status]="claim.status"
            /></app-detail-item>
            <app-detail-item label="Numéro de contrat">{{ claim.policyNumber }}</app-detail-item>
            <app-detail-item label="Type déclaré">
              <app-claim-type-badge [type]="claim.type" />
            </app-detail-item>
            <app-detail-item label="Catégorie confirmée">
              @if (claim.confirmedCategory) {
                <app-claim-type-badge [type]="claim.confirmedCategory" />
              } @else {
                Pas encore confirmée
              }
            </app-detail-item>
            <app-detail-item label="Montant réclamé">{{
              claim.claimedAmount | money
            }}</app-detail-item>
            <app-detail-item label="Date du sinistre">
              {{ claim.incidentDate | date: 'longDate' }}
            </app-detail-item>
          </app-detail-list>
        </app-section-card>

        <app-section-card icon="place" title="Lieu" [staggerIndex]="1">
          <app-detail-list>
            <app-detail-item label="Adresse">
              {{ claim.location.street ?? '–' }}
            </app-detail-item>
            <app-detail-item label="Ville">
              {{ claim.location.postalCode }} {{ claim.location.city }}
            </app-detail-item>
            <app-detail-item label="Pays">{{ claim.location.country }}</app-detail-item>
          </app-detail-list>
        </app-section-card>

        <app-section-card icon="notes" title="Description" [staggerIndex]="2">
          <app-detail-list>
            <app-detail-item label="Ce qui s’est passé" [wide]="true">
              {{ claim.description }}
            </app-detail-item>
          </app-detail-list>
        </app-section-card>
      </div>
    } @else {
      <app-loading-state [lines]="6" />
    }
  `,
})
export class ClaimOverview {
  protected readonly store = inject(ClaimDetailStore);
}
