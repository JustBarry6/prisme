import { TestBed } from '@angular/core/testing';
import {
  ActivatedRouteSnapshot,
  Router,
  RouterStateSnapshot,
  UrlTree,
  provideRouter,
} from '@angular/router';
import { Role } from '@shared/models/role';
import { AuthSession } from './auth-session';
import { CurrentUser } from './current-user';
import { authGuard, roleGuard, ROLES_DATA_KEY, startPageGuard } from './guards';

describe('guards', () => {
  let roles: Role[];
  let authenticated: boolean;
  const login = vi.fn();

  beforeEach(() => {
    roles = [];
    authenticated = true;
    login.mockReset();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: CurrentUser,
          useValue: {
            hasAnyRole: (allowed: Role[]) => allowed.some((role) => roles.includes(role)),
          },
        },
        { provide: AuthSession, useValue: { isAuthenticated: () => authenticated, login } },
      ],
    });
  });

  function route(allowed: Role[]): ActivatedRouteSnapshot {
    return { data: { [ROLES_DATA_KEY]: allowed } } as unknown as ActivatedRouteSnapshot;
  }

  const state = { url: '/claims/42' } as RouterStateSnapshot;

  it('starts the login and keeps the requested URL when not authenticated', () => {
    authenticated = false;

    const result = TestBed.runInInjectionContext(() => authGuard(route([]), state));

    expect(result).toBe(false);
    expect(login).toHaveBeenCalledWith('/claims/42');
  });

  it('lets users with one of the required roles pass', () => {
    roles = ['HANDLER'];

    expect(TestBed.runInInjectionContext(() => roleGuard(route(['HANDLER', 'ADMIN']), state))).toBe(
      true,
    );
  });

  it('sends users without the required role back to their start page', () => {
    roles = ['CUSTOMER'];

    const result = TestBed.runInInjectionContext(() => roleGuard(route(['HANDLER']), state));

    expect(result).toBeInstanceOf(UrlTree);
    expect(TestBed.inject(Router).serializeUrl(result as UrlTree)).toBe('/');
  });

  it.each([
    [['CUSTOMER'] as Role[], '/my-claims'],
    [['HANDLER', 'SENIOR_HANDLER'] as Role[], '/claims'],
    [['ADMIN'] as Role[], '/dashboard'],
    [[] as Role[], '/no-access'],
  ])('opens the start page of roles %j at %s', (userRoles, expected) => {
    roles = userRoles;

    const result = TestBed.runInInjectionContext(() => startPageGuard(route([]), state)) as UrlTree;

    expect(TestBed.inject(Router).serializeUrl(result)).toBe(expected);
  });
});
