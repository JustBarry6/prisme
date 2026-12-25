import { registerLocaleData } from '@angular/common';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import localeFr from '@angular/common/locales/fr';
import {
  ApplicationConfig,
  inject,
  LOCALE_ID,
  provideAppInitializer,
  provideBrowserGlobalErrorListeners,
} from '@angular/core';
import { MatIconRegistry } from '@angular/material/icon';
import {
  provideRouter,
  withComponentInputBinding,
  withRouterConfig,
  withViewTransitions,
} from '@angular/router';
import { provideOAuthClient } from 'angular-oauth2-oidc';
import { routes } from './app.routes';
import { AuthSession } from './core/auth/auth-session';
import { CurrentUser } from './core/auth/current-user';
import { RUNTIME_CONFIG, RuntimeConfig } from './core/config/runtime-config';
import { authInterceptor, errorInterceptor } from './core/http/interceptors';

/** The interface has a single language: French. */
const APP_LOCALE = 'fr-FR';
registerLocaleData(localeFr, APP_LOCALE);

const ICON_FONT_CLASS = 'material-symbols-outlined';

export function createAppConfig(runtimeConfig: RuntimeConfig): ApplicationConfig {
  return {
    providers: [
      provideBrowserGlobalErrorListeners(),
      { provide: LOCALE_ID, useValue: APP_LOCALE },
      { provide: RUNTIME_CONFIG, useValue: runtimeConfig },
      provideRouter(
        routes,
        // Route parameters (also of parent routes) are bound to component inputs
        withComponentInputBinding(),
        withRouterConfig({ paramsInheritanceStrategy: 'always' }),
        // Page changes are animated with the browser View Transitions API (see styles/_motion.scss)
        withViewTransitions(),
      ),
      provideHttpClient(withInterceptors([authInterceptor, errorInterceptor])),
      provideOAuthClient(),
      provideAppInitializer(async () => {
        inject(MatIconRegistry).setDefaultFontSetClass(ICON_FONT_CLASS);
        const session = inject(AuthSession);
        const currentUser = inject(CurrentUser);
        await session.initialize();
        if (session.isAuthenticated()) {
          await currentUser.load();
        }
      }),
    ],
  };
}
