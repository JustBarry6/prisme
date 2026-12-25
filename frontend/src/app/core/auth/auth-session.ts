import { Injectable, inject, signal } from '@angular/core';
import { OAuthService } from 'angular-oauth2-oidc';
import { RUNTIME_CONFIG } from '../config/runtime-config';

/**
 * OpenID Connect session with Keycloak (authorization code flow with PKCE).
 * Wraps the OIDC library so the rest of the application does not depend on it.
 */
@Injectable({ providedIn: 'root' })
export class AuthSession {
  private readonly oauth = inject(OAuthService);
  private readonly config = inject(RUNTIME_CONFIG);

  private readonly authenticated = signal(false);
  readonly isAuthenticated = this.authenticated.asReadonly();

  async initialize(): Promise<void> {
    const origin = window.location.origin;
    this.oauth.configure({
      issuer: this.config.auth.issuer,
      clientId: this.config.auth.clientId,
      scope: this.config.auth.scope,
      responseType: 'code',
      redirectUri: origin,
      postLogoutRedirectUri: origin,
      // Keycloak serves plain HTTP locally; HTTPS is enforced for every other host
      requireHttps: 'remoteOnly',
    });
    this.oauth.events.subscribe(() => this.authenticated.set(this.oauth.hasValidAccessToken()));
    this.oauth.setupAutomaticSilentRefresh();

    await this.oauth.loadDiscoveryDocumentAndTryLogin();
    this.authenticated.set(this.oauth.hasValidAccessToken());

    // After the login redirect, restore the URL the user wanted to open. Only the browser URL is changed here:
    // the router's initial navigation then runs after the user profile has been loaded (see app.config.ts).
    const returnUrl = this.oauth.state ? decodeURIComponent(this.oauth.state) : null;
    if (this.authenticated() && returnUrl?.startsWith('/')) {
      window.history.replaceState(window.history.state, '', returnUrl);
    }
  }

  /** Redirects to the Keycloak login page; the user returns to the given URL afterwards. */
  login(returnUrl: string): void {
    // The library URL-encodes the state itself
    this.oauth.initCodeFlow(returnUrl);
  }

  logout(): void {
    this.oauth.logOut();
  }

  accessToken(): string {
    return this.oauth.getAccessToken();
  }
}
