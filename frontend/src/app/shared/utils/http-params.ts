import { HttpParams } from '@angular/common/http';
import { PageRequest } from '../models/page';

type QueryValue = string | number | boolean | null | undefined;

/** Builds query parameters, skipping empty values so the API only receives filters that are set. */
export function toHttpParams(values: Record<string, QueryValue>): HttpParams {
  let params = new HttpParams();
  for (const [key, value] of Object.entries(values)) {
    if (value !== null && value !== undefined && value !== '') {
      params = params.set(key, String(value));
    }
  }
  return params;
}

/** Spring Data pagination parameters: page, size and sort=property,direction. */
export function toPageParams(request: PageRequest): Record<string, QueryValue> {
  return {
    page: request.page,
    size: request.size,
    sort: request.sort ? `${request.sort},${request.direction ?? 'asc'}` : undefined,
  };
}
