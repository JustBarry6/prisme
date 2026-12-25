package com.prisme.workflow.domain;

import com.prisme.shared.domain.Money;
import com.prisme.workflow.ClaimStatus;
import java.util.Optional;

/**
 * Request to move a claim to another status.
 *
 * @param comment optional for most transitions, mandatory as reason for a rejection
 * @param approvedAmount mandatory when approving a claim
 */
public record TransitionCommand(ClaimStatus target, Actor actor, String comment, Money approvedAmount) {

    public Optional<String> commentText() {
        return Optional.ofNullable(comment).map(String::strip).filter(text -> !text.isEmpty());
    }

    public Optional<Money> approvedAmountValue() {
        return Optional.ofNullable(approvedAmount);
    }
}
