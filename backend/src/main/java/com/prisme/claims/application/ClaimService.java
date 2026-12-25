package com.prisme.claims.application;

import com.prisme.claims.ClaimSubmittedEvent;
import com.prisme.claims.domain.Claim;
import com.prisme.claims.domain.ClaimNumber;
import com.prisme.claims.domain.ClaimRepository;
import com.prisme.claims.domain.PolicyNumber;
import com.prisme.identity.CurrentUser;
import com.prisme.shared.config.MoneyProperties;
import com.prisme.shared.domain.Money;
import com.prisme.shared.domain.ResourceNotFoundException;
import com.prisme.workflow.WorkflowLauncher;
import com.prisme.workflow.WorkflowLauncher.NewClaimWorkflow;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class ClaimService implements ClaimUseCases {

    static final String RESOURCE = "Sinistre";

    private final ClaimRepository repository;
    private final WorkflowLauncher workflowLauncher;
    private final ApplicationEventPublisher events;
    private final ClaimsProperties claimsProperties;
    private final MoneyProperties moneyProperties;
    private final Clock clock;

    ClaimService(
            ClaimRepository repository,
            WorkflowLauncher workflowLauncher,
            ApplicationEventPublisher events,
            ClaimsProperties claimsProperties,
            MoneyProperties moneyProperties,
            Clock clock) {
        this.repository = repository;
        this.workflowLauncher = workflowLauncher;
        this.events = events;
        this.claimsProperties = claimsProperties;
        this.moneyProperties = moneyProperties;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Claim submit(SubmitClaimCommand command, CurrentUser customer) {
        Instant now = clock.instant();
        Money claimedAmount = Money.of(command.claimedAmount(), moneyProperties.currency());
        Claim claim = repository.save(Claim.submit(
                nextClaimNumber(now),
                new PolicyNumber(command.policyNumber()),
                customer.id(),
                command.type(),
                command.incidentDate(),
                command.location(),
                command.description(),
                claimedAmount,
                now));

        workflowLauncher.startWorkflow(
                new NewClaimWorkflow(claim.getId(), customer.id(), customer.displayName(), claimedAmount, now));
        events.publishEvent(new ClaimSubmittedEvent(
                claim.getId(), claim.getClaimNumber().value(), claim.getType(), claimedAmount, now));
        return claim;
    }

    @Override
    public Page<Claim> search(ClaimSearchCriteria criteria, Pageable pageable) {
        return repository.findAll(ClaimSpecifications.matching(criteria), pageable);
    }

    @Override
    public Page<Claim> findOwnClaims(CurrentUser customer, Pageable pageable) {
        return repository.findByCustomerId(customer.id(), pageable);
    }

    @Override
    public Claim findVisibleClaim(UUID claimId, CurrentUser user) {
        return repository
                .findById(claimId)
                .filter(claim -> user.isHandler() || claim.belongsTo(user.id()))
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE, claimId));
    }

    private ClaimNumber nextClaimNumber(Instant now) {
        int year = now.atZone(ZoneOffset.UTC).getYear();
        return ClaimNumber.of(claimsProperties.numberPrefix(), year, repository.nextClaimNumberSequence());
    }
}
