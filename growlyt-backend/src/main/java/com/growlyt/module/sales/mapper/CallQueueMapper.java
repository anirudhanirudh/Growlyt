package com.growlyt.module.sales.mapper;

import com.growlyt.module.sales.dto.AddToQueueRequest;
import com.growlyt.module.sales.dto.CallQueueResponse;
import com.growlyt.module.sales.entity.CallQueue;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for CallQueue entity to DTOs.
 */
@Component
public class CallQueueMapper {

    public CallQueueResponse toResponse(CallQueue entity) {
        if (entity == null) return null;

        return CallQueueResponse.builder()
                .id(entity.getId())
                .lead(mapLead(entity))
                .agent(mapAgent(entity))
                .script(mapScript(entity))
                .priority(entity.getPriority())
                .priorityDisplayName(entity.getPriorityEnum() != null ?
                        entity.getPriorityEnum().getDisplayName() : null)
                .status(entity.getStatus())
                .statusDisplayName(entity.getStatusEnum().getDisplayName())
                .scheduling(CallQueueResponse.SchedulingInfo.builder()
                        .scheduledAt(entity.getScheduledAt())
                        .startedAt(entity.getStartedAt())
                        .completedAt(entity.getCompletedAt())
                        .retryCount(entity.getRetryCount())
                        .maxRetries(entity.getMaxRetries())
                        .nextRetryAt(entity.getNextRetryAt())
                        .build())
                .context(entity.getCallContext())
                .resultCallId(entity.getResultCallId())
                .failureReason(entity.getFailureReason())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public List<CallQueueResponse> toResponseList(List<CallQueue> entities) {
        return entities.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public CallQueue toEntity(AddToQueueRequest request) {
        return CallQueue.builder()
                .priority(request.getPriority())
                .scheduledAt(request.getScheduledAt())
                .maxRetries(request.getMaxRetries() != null ? request.getMaxRetries() : 3)
                .callContext(request.getContext())
                .build();
    }

    private CallQueueResponse.LeadSummary mapLead(CallQueue entity) {
        if (entity.getSalesLead() == null) return null;

        return CallQueueResponse.LeadSummary.builder()
                .id(entity.getSalesLead().getId())
                .name(entity.getSalesLead().getFullName())
                .company(entity.getSalesLead().getCompany())
                .phone(entity.getSalesLead().getPhone())
                .priority(entity.getSalesLead().getPriority())
                .build();
    }

    private CallQueueResponse.AgentSummary mapAgent(CallQueue entity) {
        if (entity.getAgent() == null) return null;

        return CallQueueResponse.AgentSummary.builder()
                .id(entity.getAgent().getId())
                .name(entity.getAgent().getName())
                .build();
    }

    private CallQueueResponse.ScriptSummary mapScript(CallQueue entity) {
        if (entity.getScript() == null) return null;

        return CallQueueResponse.ScriptSummary.builder()
                .id(entity.getScript().getId())
                .name(entity.getScript().getName())
                .build();
    }
}
