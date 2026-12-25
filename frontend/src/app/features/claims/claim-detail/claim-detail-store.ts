import { Injectable, inject } from '@angular/core';
import { rxResource, toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { map } from 'rxjs';
import { ClaimsApi } from '../data-access/claims-api';

const CLAIM_ID_PARAM = 'claimId';

/**
 * State of the claim page, shared by the page frame and its overview tab. Provided by {@link ClaimDetail}, so every
 * opened claim gets its own instance; the claim follows the :claimId route parameter.
 */
@Injectable()
export class ClaimDetailStore {
  private readonly claimsApi = inject(ClaimsApi);
  private readonly claimId = toSignal(
    inject(ActivatedRoute).paramMap.pipe(map((params) => params.get(CLAIM_ID_PARAM))),
  );

  readonly claim = rxResource({
    params: () => this.claimId() ?? undefined,
    stream: ({ params }) => this.claimsApi.get(params),
  });
}
