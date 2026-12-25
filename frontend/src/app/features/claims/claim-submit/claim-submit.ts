import { CurrencyPipe, DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIcon } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatStepperIntl, MatStepperModule } from '@angular/material/stepper';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { RUNTIME_CONFIG } from '@core/config/runtime-config';
import { Notifier } from '@core/notifications/notifier';
import { ClaimType } from '@shared/models/claim-type';
import { ClaimTypePicker } from '@shared/ui/claim-type-picker';
import { DetailItem, DetailList } from '@shared/ui/detail-list';
import { ClaimTypeLabelPipe } from '@shared/ui/label.pipes';
import { PageHeader } from '@shared/ui/page-header';
import { SectionCard } from '@shared/ui/section-card';
import { toIsoDate } from '@shared/utils/dates';
import {
  COUNTRY_CODE_PATTERN,
  DESCRIPTION_MAX_LENGTH,
  MIN_CLAIM_AMOUNT,
  POLICY_NUMBER_PATTERN,
  SubmitClaimRequest,
} from '../data-access/claim.model';
import { ClaimsApi } from '../data-access/claims-api';
import { FrenchStepperIntl } from '../ui/material-labels';

const DEFAULT_COUNTRY = 'FR';

/** Multi step form in which a customer reports a new claim. */
@Component({
  selector: 'app-claim-submit',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    ReactiveFormsModule,
    MatStepperModule,
    MatFormFieldModule,
    MatInputModule,
    MatDatepickerModule,
    MatButtonModule,
    MatIcon,
    PageHeader,
    SectionCard,
    DetailList,
    DetailItem,
    ClaimTypePicker,
    ClaimTypeLabelPipe,
    CurrencyPipe,
    DatePipe,
  ],
  providers: [{ provide: MatStepperIntl, useClass: FrenchStepperIntl }],
  templateUrl: './claim-submit.html',
  styleUrl: './claim-submit.scss',
})
export class ClaimSubmit {
  private readonly claimsApi = inject(ClaimsApi);
  private readonly router = inject(Router);
  private readonly notifier = inject(Notifier);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly descriptionMaxLength = DESCRIPTION_MAX_LENGTH;
  protected readonly minAmount = MIN_CLAIM_AMOUNT;
  protected readonly currency = inject(RUNTIME_CONFIG).currency;
  protected readonly today = new Date();
  protected readonly submitting = signal(false);

  protected readonly policyStep = this.fb.group({
    policyNumber: ['', [Validators.required, Validators.pattern(POLICY_NUMBER_PATTERN)]],
    type: this.fb.control<ClaimType | null>(null, Validators.required),
  });

  protected readonly incidentStep = this.fb.group({
    incidentDate: this.fb.control<Date | null>(null, Validators.required),
    street: [''],
    postalCode: ['', Validators.required],
    city: ['', Validators.required],
    country: [DEFAULT_COUNTRY, [Validators.required, Validators.pattern(COUNTRY_CODE_PATTERN)]],
  });

  protected readonly damageStep = this.fb.group({
    description: ['', [Validators.required, Validators.maxLength(DESCRIPTION_MAX_LENGTH)]],
    claimedAmount: this.fb.control<number | null>(null, [
      Validators.required,
      Validators.min(MIN_CLAIM_AMOUNT),
    ]),
  });

  protected submit(): void {
    if (this.policyStep.invalid || this.incidentStep.invalid || this.damageStep.invalid) {
      return;
    }
    this.submitting.set(true);
    this.claimsApi
      .submit(this.toRequest())
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe((claim) => {
        this.notifier.success(
          `Sinistre ${claim.claimNumber} déclaré. Vous pouvez maintenant ajouter des documents.`,
        );
        void this.router.navigate(['/claims', claim.id, 'documents']);
      });
  }

  private toRequest(): SubmitClaimRequest {
    const policy = this.policyStep.getRawValue();
    const incident = this.incidentStep.getRawValue();
    const damage = this.damageStep.getRawValue();
    return {
      policyNumber: policy.policyNumber.trim(),
      type: policy.type as ClaimType,
      incidentDate: toIsoDate(incident.incidentDate) as string,
      location: {
        street: incident.street.trim() || null,
        postalCode: incident.postalCode.trim(),
        city: incident.city.trim(),
        country: incident.country,
      },
      description: damage.description.trim(),
      claimedAmount: damage.claimedAmount as number,
    };
  }
}
