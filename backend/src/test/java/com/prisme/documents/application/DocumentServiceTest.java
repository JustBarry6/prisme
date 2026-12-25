package com.prisme.documents.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.prisme.claims.ClaimLookup;
import com.prisme.claims.ClaimLookup.ClaimDetails;
import com.prisme.claims.ClaimType;
import com.prisme.documents.domain.Document;
import com.prisme.documents.domain.DocumentRepository;
import com.prisme.identity.CurrentUser;
import com.prisme.identity.Role;
import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.shared.domain.Money;
import com.prisme.shared.domain.ResourceNotFoundException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.unit.DataSize;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    private static final byte[] PDF = "%PDF-1.7 test".getBytes(StandardCharsets.US_ASCII);
    private static final CurrentUser OWNER =
            new CurrentUser(UUID.randomUUID(), "customer", "Demo Customer", Set.of(Role.CUSTOMER));

    @Mock
    private DocumentRepository repository;

    @Mock
    private DocumentStorage storage;

    @Mock
    private ClaimLookup claimLookup;

    private DocumentService service;
    private final UUID claimId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        var properties = new DocumentProperties(
                Path.of("unused"), DataSize.ofMegabytes(10), List.of("application/pdf", "image/png"), 1000);
        service = new DocumentService(
                repository, storage, claimLookup, properties, Clock.fixed(Instant.EPOCH, ZoneOffset.UTC));
    }

    @Test
    void storesTheContentUnderAGeneratedKeyAndSavesTheMetadata() {
        when(claimLookup.findDetails(claimId)).thenReturn(Optional.of(claimOwnedBy(OWNER.id())));
        when(repository.save(any(Document.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Document document = service.upload(claimId, new UploadedFile("C:\\scans\\invoice.pdf", PDF), OWNER);

        assertThat(document.getOriginalFileName()).isEqualTo("invoice.pdf");
        assertThat(document.getContentType()).isEqualTo("application/pdf");
        assertThat(document.getChecksum()).hasSize(64);
        verify(storage).store(eq(document.getStorageKey()), eq(PDF));
    }

    @Test
    void rejectsFileTypesThatAreNotAllowed() {
        when(claimLookup.findDetails(claimId)).thenReturn(Optional.of(claimOwnedBy(OWNER.id())));
        byte[] executable = {0x4D, 0x5A, 0x00, 0x00};

        assertThatThrownBy(() -> service.upload(claimId, new UploadedFile("invoice.pdf", executable), OWNER))
                .isInstanceOf(BusinessRuleViolationException.class)
                .extracting("code")
                .isEqualTo(DocumentService.UNSUPPORTED_TYPE_CODE);
        verify(storage, never()).store(anyString(), any());
    }

    @Test
    void hidesClaimsOfOtherCustomers() {
        when(claimLookup.findDetails(claimId)).thenReturn(Optional.of(claimOwnedBy(UUID.randomUUID())));

        assertThatThrownBy(() -> service.upload(claimId, new UploadedFile("invoice.pdf", PDF), OWNER))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private ClaimDetails claimOwnedBy(UUID customerId) {
        return new ClaimDetails(
                claimId,
                "CLM-2026-000001",
                customerId,
                ClaimType.WATER_DAMAGE,
                LocalDate.EPOCH,
                "Burst pipe",
                Money.of(BigDecimal.TEN, Currency.getInstance("EUR")));
    }
}
