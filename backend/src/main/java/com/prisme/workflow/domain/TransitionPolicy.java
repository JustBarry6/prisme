package com.prisme.workflow.domain;

import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.shared.domain.OperationNotPermittedException;
import com.prisme.workflow.ClaimStatus;
import com.prisme.workflow.domain.rules.TransitionGuard;
import com.prisme.workflow.domain.rules.TransitionRule;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Combines the state machine (which transitions exist) with the guards (who may perform them) and the rules
 * (which input they need). New rules are added as new classes, existing code does not change.
 */
public final class TransitionPolicy {

    public static final String INVALID_TRANSITION_CODE = "INVALID_TRANSITION";

    private final List<TransitionGuard> guards;
    private final List<TransitionRule> rules;

    public TransitionPolicy(List<TransitionGuard> guards, List<TransitionRule> rules) {
        this.guards = List.copyOf(guards);
        this.rules = List.copyOf(rules);
    }

    /** Transitions the actor may currently perform; used by the user interface to offer only valid actions. */
    public Set<ClaimStatus> availableTargets(ClaimWorkflow workflow, Actor actor) {
        Set<ClaimStatus> available = EnumSet.noneOf(ClaimStatus.class);
        for (ClaimStatus target : workflow.getStatus().allowedTargets()) {
            if (guards.stream().allMatch(guard -> guard.permits(workflow, actor, target))) {
                available.add(target);
            }
        }
        return available;
    }

    public void verify(ClaimWorkflow workflow, TransitionCommand command) {
        if (!workflow.getStatus().canTransitionTo(command.target())) {
            throw new BusinessRuleViolationException(
                    INVALID_TRANSITION_CODE,
                    "Un sinistre ne peut pas passer du statut « %s » au statut « %s »"
                            .formatted(
                                    workflow.getStatus().label(),
                                    command.target().label()));
        }
        for (TransitionGuard guard : guards) {
            if (!guard.permits(workflow, command.actor(), command.target())) {
                throw new OperationNotPermittedException(guard.denialMessage());
            }
        }
        rules.forEach(rule -> rule.check(workflow, command));
    }
}
