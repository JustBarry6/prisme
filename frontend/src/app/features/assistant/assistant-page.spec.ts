import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { RUNTIME_CONFIG, RuntimeConfig } from '@core/config/runtime-config';
import { Notifier } from '@core/notifications/notifier';
import { AssistantPage } from './assistant-page';
import { AnalysisStatus, AssistantApi } from './data-access/assistant-api';

const POLL_INTERVAL_MS = 5;

describe('AssistantPage', () => {
  it('keeps asking until the analysis is finished', async () => {
    const answers: AnalysisStatus[] = ['PENDING', 'PENDING', 'PENDING', 'FAILED'];
    const latest = vi.fn(() => {
      const status = answers.shift() ?? 'FAILED';
      return of({ id: '1', status, failureReason: 'modèle indisponible' });
    });
    TestBed.configureTestingModule({
      providers: [
        { provide: AssistantApi, useValue: { latest } },
        { provide: Notifier, useValue: {} },
        {
          provide: RUNTIME_CONFIG,
          useValue: { assistant: { pollIntervalMs: POLL_INTERVAL_MS } } as RuntimeConfig,
        },
      ],
    });
    const fixture = TestBed.createComponent(AssistantPage);
    fixture.componentRef.setInput('claimId', 'claim-1');
    fixture.autoDetectChanges();

    await vi.waitFor(() =>
      expect(fixture.nativeElement.textContent).toContain('L’analyse a échoué'),
    );
    expect(latest).toHaveBeenCalledTimes(4);
  });
});
