import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Role } from '@shared/models/role';
import { AuthSession } from './auth-session';
import { CurrentUser } from './current-user';

/** Route data key holding the roles allowed to open a route. */
export const ROLES_DATA_KEY = 'roles';

/** Starts the login when the user is not authenticated. */
export const authGuard: CanActivateFn = (_route, state) => {
  const session = inject(AuthSession);
  if (session.isAuthenticated()) {
    return true;
  }
  session.login(state.url);
  return false;
};

/** Allows the route only for the roles listed in the route data; others are sent to their start page. */
export const roleGuard: CanActivateFn = (route) => {
  const roles = (route.data[ROLES_DATA_KEY] ?? []) as Role[];
  return inject(CurrentUser).hasAnyRole(roles) || inject(Router).createUrlTree(['/']);
};

/** Start page per role. The first matching entry wins. */
const START_PAGES: readonly { role: Role; path: string }[] = [
  { role: 'HANDLER', path: '/claims' },
  { role: 'CUSTOMER', path: '/my-claims' },
  { role: 'ADMIN', path: '/dashboard' },
];

export const startPageGuard: CanActivateFn = () => {
  const currentUser = inject(CurrentUser);
  const startPage = START_PAGES.find(({ role }) => currentUser.hasAnyRole([role]));
  return inject(Router).createUrlTree([startPage?.path ?? '/no-access']);
};
