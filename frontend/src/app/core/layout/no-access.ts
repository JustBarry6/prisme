import { ChangeDetectionStrategy, Component } from '@angular/core';
import { EmptyState } from '@shared/ui/empty-state';

/** Shown to authenticated users without any platform role. */
@Component({
  selector: 'app-no-access',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [EmptyState],
  template: `
    <app-empty-state
      icon="lock"
      message="Votre compte n’a encore aucun rôle sur cette plateforme. Contactez un administrateur."
    />
  `,
})
export class NoAccess {}
