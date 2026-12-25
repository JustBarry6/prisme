import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthSession } from '../auth/auth-session';
import { RUNTIME_CONFIG, RuntimeConfig } from '../config/runtime-config';
import { Notifier } from '../notifications/notifier';
import { authInterceptor, errorInterceptor } from './interceptors';

describe('HTTP interceptors', () => {
  const login = vi.fn();
  const error = vi.fn();
  let http: HttpClient;
  let backend: HttpTestingController;

  beforeEach(() => {
    login.mockReset();
    error.mockReset();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor, errorInterceptor])),
        provideHttpClientTesting(),
        { provide: RUNTIME_CONFIG, useValue: { apiBaseUrl: '/api/v1' } as RuntimeConfig },
        { provide: AuthSession, useValue: { accessToken: () => 'token-123', login } },
        { provide: Notifier, useValue: { error } },
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
  });

  afterEach(() => backend.verify());

  it('adds the bearer token to API requests', () => {
    http.get('/api/v1/me').subscribe();

    expect(backend.expectOne('/api/v1/me').request.headers.get('Authorization')).toBe(
      'Bearer token-123',
    );
  });

  it('never sends the token to other hosts', () => {
    http.get('https://fonts.example.com/font.css').subscribe();

    expect(
      backend.expectOne('https://fonts.example.com/font.css').request.headers.has('Authorization'),
    ).toBe(false);
  });

  it('shows the problem detail of failed requests', () => {
    http.get('/api/v1/claims').subscribe({ error: () => undefined });

    backend
      .expectOne('/api/v1/claims')
      .flush(
        { detail: 'Only claim handlers can change the status' },
        { status: 403, statusText: 'Forbidden' },
      );

    expect(error).toHaveBeenCalledWith('Only claim handlers can change the status');
  });

  it('starts a new login when the session has expired', () => {
    http.get('/api/v1/claims').subscribe({ error: () => undefined });

    backend.expectOne('/api/v1/claims').flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(login).toHaveBeenCalled();
    expect(error).not.toHaveBeenCalled();
  });
});
