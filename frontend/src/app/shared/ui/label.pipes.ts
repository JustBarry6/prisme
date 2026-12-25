import { Pipe, PipeTransform } from '@angular/core';
import { CLAIM_STATUS_LABELS, ClaimStatus } from '../models/claim-status';
import { CLAIM_TYPE_LABELS, ClaimType } from '../models/claim-type';
import { ROLE_LABELS, Role } from '../models/role';

@Pipe({ name: 'claimTypeLabel' })
export class ClaimTypeLabelPipe implements PipeTransform {
  transform(type: ClaimType | null | undefined): string {
    return type ? CLAIM_TYPE_LABELS[type] : '';
  }
}

@Pipe({ name: 'claimStatusLabel' })
export class ClaimStatusLabelPipe implements PipeTransform {
  transform(status: ClaimStatus | null | undefined): string {
    return status ? CLAIM_STATUS_LABELS[status] : '';
  }
}

@Pipe({ name: 'roleLabel' })
export class RoleLabelPipe implements PipeTransform {
  transform(role: Role): string {
    return ROLE_LABELS[role];
  }
}
