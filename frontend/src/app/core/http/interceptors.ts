import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthSession } from '../auth/auth-session';
import { RUNTIME_CONFIG } from '../config/runtime-config';
import { Notifier } from '../notifications/notifier';
import { problemMessage } from './problem-detail';

/** Adds the access token to API requests only, never to third party URLs. */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const config = inject(RUNTIME_CONFIG);
  if (!request.url.startsWith(config.apiBaseUrl)) {
    return next(request);
  }
  const token = inject(AuthSession).accessToken();
  return next(
    token ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : request,
  );
};

/** Central error handling: expired sessions start a new login, other errors are shown to the user. */
export const errorInterceptor: HttpInterceptorFn = (request, next) => {
  const session = inject(AuthSession);
  const router = inject(Router);
  const notifier = inject(Notifier);
  return next(request).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        if (error.status === 401) {
          session.login(router.url);
        } else {
          notifier.error(problemMessage(error));
        }
      }
      return throwError(() => error);
    }),
  );
};
