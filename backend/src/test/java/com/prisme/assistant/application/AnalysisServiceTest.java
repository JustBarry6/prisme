package com.prisme.assistant.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.prisme.assistant.domain.AnalysisStatus;
import com.prisme.assistant.domain.ClaimAnalysis;
import com.prisme.assistant.domain.ClaimAnalysisRepository;
import com.prisme.assistant.domain.ExtractedFields;
import com.prisme.claims.ClaimCategorization;
import com.prisme.claims.ClaimLookup;
import com.prisme.claims.ClaimLookup.ClaimDetails;
import com.prisme.claims.ClaimType;
import com.prisme.identity.CurrentUser;
import com.prisme.identity.Role;
import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.shared.domain.Money;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class AnalysisServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-20T10:00:00Z");
    private static final CurrentUser HANDLER =
            new CurrentUser(UUID.randomUUID(), "handler", "Demo Handler", Set.of(Role.HANDLER));

    @Mock
    private ClaimAnalysisRepository repository;

    @Mock
    private ClaimLookup claimLookup;

    @Mock
    private ClaimCategorization claimCategorization;

    @Mock
    private ApplicationEventPublisher events;

    private AnalysisService service;
    private final UUID claimId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        service = new AnalysisService(
                repository, claimLookup, claimCategorization, events, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void returnsTheRunningAnalysisInsteadOfStartingASecondOne() {
        ClaimAnalysis running = ClaimAnalysis.request(claimId, HANDLER.id(), NOW);
        when(claimLookup.findDetails(claimId)).thenReturn(Optional.of(claim()));
        when(repository.findFirstByClaimIdOrderByRequestedAtDesc(claimId)).thenReturn(Optional.of(running));

        assertThat(service.requestAnalysis(claimId, HANDLER)).isSameAs(running);
        verify(events, never()).publishEvent(any());
    }

    @Test
    void acceptingConfirmsTheCategoryChosenByTheHandler() {
        ClaimAnalysis analysis = completedAnalysis();
        when(repository.findById(analysis.getId())).thenReturn(Optional.of(analysis));

        service.accept(analysis.getId(), ClaimType.STORM, HANDLER);

        assertThat(analysis.getStatus()).isEqualTo(AnalysisStatus.ACCEPTED);
        assertThat(analysis.getAcceptedCategory()).isEqualTo(ClaimType.STORM);
        verify(claimCategorization).confirmCategory(claimId, ClaimType.STORM);
    }

    @Test
    void aPendingAnalysisCannotBeAccepted() {
        ClaimAnalysis pending = ClaimAnalysis.request(claimId, HANDLER.id(), NOW);
        when(repository.findById(pending.getId())).thenReturn(Optional.of(pending));

        assertThatThrownBy(() -> service.accept(pending.getId(), ClaimType.FIRE, HANDLER))
                .isInstanceOf(BusinessRuleViolationException.class);
        verify(claimCategorization, never()).confirmCategory(any(), any());
    }

    private ClaimAnalysis completedAnalysis() {
        ClaimAnalysis analysis = ClaimAnalysis.request(claimId, HANDLER.id(), NOW);
        analysis.complete(
                "Burst pipe in the kitchen",
                new ExtractedFields(LocalDate.EPOCH, BigDecimal.TEN, "water"),
                ClaimType.WATER_DAMAGE,
                "test-model",
                NOW);
        return analysis;
    }

    private ClaimDetails claim() {
        return new ClaimDetails(
                claimId,
                "CLM-2026-000001",
                UUID.randomUUID(),
                ClaimType.WATER_DAMAGE,
                LocalDate.EPOCH,
                "Burst pipe",
                Money.of(BigDecimal.TEN, Currency.getInstance("EUR")));
    }
}
