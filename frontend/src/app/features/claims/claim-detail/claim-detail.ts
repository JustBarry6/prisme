import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatTabsModule } from '@angular/material/tabs';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { CurrentUser } from '@core/auth/current-user';
import { Role } from '@shared/models/role';
import { ClaimTypeLabelPipe } from '@shared/ui/label.pipes';
import { LoadingState } from '@shared/ui/loading-state';
import { MoneyPipe } from '@shared/ui/money.pipe';
import { PageHeader } from '@shared/ui/page-header';
import { ClaimDetailStore } from './claim-detail-store';

interface ClaimTab {
  path: string;
  label: string;
  icon: string;
  roles: readonly Role[];
}

/** Tabs of the claim page. Each tab is a lazy loaded route of its own feature. */
const CLAIM_TABS: readonly ClaimTab[] = [
  { path: 'overview', label: 'Aperçu', icon: 'description', roles: ['CUSTOMER', 'HANDLER'] },
  { path: 'workflow', label: 'Traitement', icon: 'account_tree', roles: ['CUSTOMER', 'HANDLER'] },
  { path: 'documents', label: 'Documents', icon: 'attach_file', roles: ['CUSTOMER', 'HANDLER'] },
  { path: 'assistant', label: 'Assistant', icon: 'auto_awesome', roles: ['HANDLER'] },
];

/** Frame of the claim page: header and tab navigation, the active tab is rendered in the router outlet. */
@Component({
  selector: 'app-claim-detail',
  changeDetection: ChangeDetectionStrategy.OnPush,
  providers: [ClaimDetailStore],
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatTabsModule,
    MatButtonModule,
    MatIcon,
    PageHeader,
    LoadingState,
    ClaimTypeLabelPipe,
    MoneyPipe,
    DatePipe,
  ],
  templateUrl: './claim-detail.html',
  styleUrl: './claim-detail.scss',
})
export class ClaimDetail {
  private readonly currentUser = inject(CurrentUser);
  protected readonly store = inject(ClaimDetailStore);

  protected readonly tabs = computed(() =>
    CLAIM_TABS.filter((tab) => this.currentUser.hasAnyRole(tab.roles)),
  );
  protected readonly backLink = computed(() =>
    this.currentUser.hasAnyRole(['HANDLER']) ? '/claims' : '/my-claims',
  );
}
