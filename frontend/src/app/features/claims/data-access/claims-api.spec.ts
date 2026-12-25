import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { RUNTIME_CONFIG, RuntimeConfig } from '@core/config/runtime-config';
import { EMPTY_CLAIM_FILTER } from './claim.model';
import { ClaimsApi } from './claims-api';

describe('ClaimsApi', () => {
  let api: ClaimsApi;
  let backend: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: RUNTIME_CONFIG, useValue: { apiBaseUrl: '/api/v1' } as RuntimeConfig },
      ],
    });
    api = TestBed.inject(ClaimsApi);
    backend = TestBed.inject(HttpTestingController);
  });

  afterEach(() => backend.verify());

  it('sends filters, pagination and sorting as query parameters', () => {
    api
      .search(
        { ...EMPTY_CLAIM_FILTER, status: 'IN_REVIEW', minAmount: 500 },
        { page: 1, size: 20, sort: 'claimedAmount', direction: 'desc' },
      )
      .subscribe();

    const request = backend.expectOne((req) => req.url === '/api/v1/claims');
    expect(request.request.params.toString()).toBe(
      'status=IN_REVIEW&minAmount=500&page=1&size=20&sort=claimedAmount,desc',
    );
    request.flush({ content: [], page: 1, size: 20, totalElements: 0, totalPages: 0 });
  });

  it('submits a new claim', () => {
    const body = {
      policyNumber: 'POL-12345678',
      type: 'THEFT' as const,
      incidentDate: '2026-11-01',
      location: { street: null, postalCode: '10115', city: 'Berlin', country: 'DE' },
      description: 'Bicycle stolen',
      claimedAmount: 900,
    };

    api.submit(body).subscribe();

    const request = backend.expectOne('/api/v1/claims');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(body);
    request.flush({});
  });
});
