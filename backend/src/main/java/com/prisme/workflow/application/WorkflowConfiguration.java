package com.prisme.workflow.application;

import com.prisme.shared.config.MoneyProperties;
import com.prisme.shared.domain.Money;
import com.prisme.workflow.domain.TransitionPolicy;
import com.prisme.workflow.domain.rules.ApprovedAmountRule;
import com.prisme.workflow.domain.rules.AssigneeGuard;
import com.prisme.workflow.domain.rules.HandlerRoleGuard;
import com.prisme.workflow.domain.rules.RejectionReasonRule;
import com.prisme.workflow.domain.rules.SeniorApprovalRule;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Assembles the transition policy. The domain rules stay free of Spring; only their configuration lives here.
 */
@Configuration(proxyBeanMethods = false)
class WorkflowConfiguration {

    @Bean
    SeniorApprovalRule seniorApprovalRule(WorkflowProperties workflow, MoneyProperties money) {
        return new SeniorApprovalRule(Money.of(workflow.seniorApprovalThreshold(), money.currency()));
    }

    @Bean
    TransitionPolicy transitionPolicy(SeniorApprovalRule seniorApprovalRule) {
        return new TransitionPolicy(
                List.of(new HandlerRoleGuard(), new AssigneeGuard()),
                List.of(new RejectionReasonRule(), new ApprovedAmountRule(), seniorApprovalRule));
    }
}
