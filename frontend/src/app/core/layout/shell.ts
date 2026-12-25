import { BreakpointObserver, Breakpoints } from '@angular/cdk/layout';
import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatMenuModule } from '@angular/material/menu';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { map } from 'rxjs';
import { RoleLabelPipe } from '@shared/ui/label.pipes';
import { AuthSession } from '../auth/auth-session';
import { CurrentUser } from '../auth/current-user';
import { NAVIGATION_ITEMS } from './navigation';
import { PrismLogo } from './prism-logo';

/** Application frame: navigation panel with the brand and the account, and the page content. */
@Component({
  selector: 'app-shell',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatSidenavModule,
    MatListModule,
    MatMenuModule,
    MatButtonModule,
    MatIcon,
    RoleLabelPipe,
    PrismLogo,
  ],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
})
export class Shell {
  private readonly session = inject(AuthSession);
  protected readonly currentUser = inject(CurrentUser);

  protected readonly isHandset = toSignal(
    inject(BreakpointObserver)
      .observe(Breakpoints.Handset)
      .pipe(map((result) => result.matches)),
    { initialValue: false },
  );

  protected readonly navigationItems = computed(() =>
    NAVIGATION_ITEMS.filter((item) => this.currentUser.hasAnyRole(item.roles)),
  );

  protected logout(): void {
    this.session.logout();
  }
}
