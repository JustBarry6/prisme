package com.prisme.claims.web;

import com.prisme.claims.ClaimType;
import com.prisme.claims.application.SubmitClaimCommand;
import com.prisme.claims.domain.Claim;
import com.prisme.claims.domain.ClaimNumber;
import com.prisme.claims.domain.IncidentLocation;
import com.prisme.claims.domain.PolicyNumber;
import com.prisme.shared.domain.Money;
import com.prisme.shared.web.MoneyResponse;
import java.util.Optional;
import org.mapstruct.Mapper;

@Mapper
interface ClaimWebMapper {

    SubmitClaimCommand toCommand(SubmitClaimRequest request);

    IncidentLocation toLocation(SubmitClaimRequest.LocationRequest location);

    ClaimResponse toResponse(Claim claim);

    ClaimSummaryResponse toSummary(Claim claim);

    default MoneyResponse toMoney(Money money) {
        return MoneyResponse.from(money);
    }

    default String toText(ClaimNumber claimNumber) {
        return claimNumber.value();
    }

    default String toText(PolicyNumber policyNumber) {
        return policyNumber.value();
    }

    default ClaimType unwrap(Optional<ClaimType> category) {
        return category.orElse(null);
    }
}
