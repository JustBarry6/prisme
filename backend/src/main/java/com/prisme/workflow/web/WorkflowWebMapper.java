package com.prisme.workflow.web;

import com.prisme.shared.domain.Money;
import com.prisme.shared.web.MoneyResponse;
import com.prisme.workflow.application.TransitionRequest;
import com.prisme.workflow.application.WorkflowView;
import com.prisme.workflow.domain.StatusTransition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
interface WorkflowWebMapper {

    @Mapping(target = "claimId", source = "workflow.claimId")
    @Mapping(target = "status", source = "workflow.status")
    @Mapping(target = "assigneeId", source = "workflow.assigneeId")
    @Mapping(target = "assigneeName", source = "workflow.assigneeName")
    @Mapping(target = "claimedAmount", source = "workflow.claimedAmount")
    @Mapping(target = "approvedAmount", source = "workflow.approvedAmount")
    @Mapping(target = "history", source = "workflow.history")
    WorkflowResponse toResponse(WorkflowView view);

    WorkflowResponse.HistoryEntry toHistoryEntry(StatusTransition transition);

    TransitionRequest toRequest(TransitionRequestBody body);

    default MoneyResponse toMoney(Money money) {
        return MoneyResponse.from(money);
    }
}
