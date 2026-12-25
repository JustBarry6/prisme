import { toHttpParams, toPageParams } from './http-params';

describe('toHttpParams', () => {
  it('skips empty values so that only active filters are sent', () => {
    const params = toHttpParams({
      status: 'PAID',
      type: null,
      minAmount: undefined,
      city: '',
      page: 0,
    });

    expect(params.keys()).toEqual(['status', 'page']);
    expect(params.get('page')).toBe('0');
  });
});

describe('toPageParams', () => {
  it('uses the Spring Data sort format', () => {
    expect(toPageParams({ page: 2, size: 20, sort: 'submittedAt', direction: 'desc' })).toEqual({
      page: 2,
      size: 20,
      sort: 'submittedAt,desc',
    });
  });

  it('omits the sort when none is set', () => {
    expect(toPageParams({ page: 0, size: 10 })['sort']).toBeUndefined();
  });
});
