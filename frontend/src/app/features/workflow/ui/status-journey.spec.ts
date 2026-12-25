import { TestBed } from '@angular/core/testing';
import { ClaimStatus } from '@shared/models/claim-status';
import { StatusJourney } from './status-journey';

describe('StatusJourney', () => {
  function stepStates(status: ClaimStatus, rejectedFrom: ClaimStatus | null = null): string[] {
    const fixture = TestBed.createComponent(StatusJourney);
    fixture.componentRef.setInput('status', status);
    fixture.componentRef.setInput('rejectedFrom', rejectedFrom);
    fixture.detectChanges();
    const steps = (fixture.nativeElement as HTMLElement).querySelectorAll('.step');
    return Array.from(steps).map(
      (step) => `${step.textContent?.trim()}:${step.getAttribute('data-state')}`,
    );
  }

  it('marks earlier steps as done and later ones as upcoming', () => {
    expect(stepStates('ASSESSMENT')).toEqual([
      'checkDéclaré:done',
      'checkEn examen:done',
      'radio_button_checkedEn expertise:current',
      '4Accepté:upcoming',
      '5Payé:upcoming',
    ]);
  });

  it('ends the journey with the rejection after the last reached step', () => {
    expect(stepStates('REJECTED', 'IN_REVIEW')).toEqual([
      'checkDéclaré:done',
      'checkEn examen:done',
      'blockRefusé:current',
    ]);
  });
});
