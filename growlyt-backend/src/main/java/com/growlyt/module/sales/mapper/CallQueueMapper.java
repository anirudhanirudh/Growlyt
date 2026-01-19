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
                .scheduledAt(entity.getScheduledAt())
                .maxAttempts(entity.getMaxAttempts())
                .attemptNumber(entity.getAttemptNumber())
                .status(entity.getStatus())
                .statusDisplayName(entity.getStatusEnum().getDisplayName())
                .lastAttemptAt(entity.getLastAttemptAt())
                .nextAttemptAt(entity.getNextAttemptAt())
                .resultCallId(entity.getResultCall() != null ? entity.getResultCall().getId() : null)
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
                .maxAttempts(request.getMaxAttempts() != null ? request.getMaxAttempts() : 3)
                .build();
    }

    private CallQueueResponse.LeadSummary mapLead(CallQueue entity) {
        if (entity.getSalesLead() == null) return null;

        return CallQueueResponse.LeadSummary.builder()
                .id(entity.getSalesLead().getId())
                .name(entity.getSalesLead().getFullName())
                .company(entity.getSalesLead().getCompany())
                .phone(entity.getSalesLead().getPhone())
                .score(entity.getSalesLead().getTotalScore())
                .priority(entity.getSalesLead().getPriority() != null ?
                        entity.getSalesLead().getPriority().toString() : null)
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
                .type(entity.getScript().getScriptType())
                .build();
    }
}
