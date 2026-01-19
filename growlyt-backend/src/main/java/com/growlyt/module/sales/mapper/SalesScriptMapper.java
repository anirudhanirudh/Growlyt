package com.growlyt.module.sales.mapper;

import com.growlyt.module.sales.dto.CreateSalesScriptRequest;
import com.growlyt.module.sales.dto.SalesScriptResponse;
import com.growlyt.module.sales.entity.SalesScript;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for SalesScript entity to DTOs.
 */
@Component
public class SalesScriptMapper {

    public SalesScriptResponse toResponse(SalesScript entity) {
        if (entity == null) return null;

        return SalesScriptResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .type(entity.getType())
                .typeDisplayName(entity.getTypeEnum().getDisplayName())
                .industry(entity.getIndustry())
                .targetPersona(entity.getTargetPersona())
                .content(SalesScriptResponse.ScriptContent.builder()
                        .openingLines(entity.getOpeningLines())
                        .discoveryQuestions(entity.getDiscoveryQuestions())
                        .valuePropositions(entity.getValuePropositions())
                        .objectionHandlers(entity.getObjectionHandlers())
                        .closingLines(entity.getClosingLines())
                        .voicemailScript(entity.getVoicemailScript())
                        .build())
                .variables(entity.getVariables())
                .performance(SalesScriptResponse.PerformanceMetrics.builder()
                        .timesUsed(entity.getTimesUsed())
                        .successRate(entity.getSuccessRate())
                        .avgCallDuration(entity.getAvgCallDuration())
                        .build())
                .isActive(Boolean.TRUE.equals(entity.getIsActive()))
                .isTemplate(Boolean.TRUE.equals(entity.getIsTemplate()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<SalesScriptResponse> toResponseList(List<SalesScript> entities) {
        return entities.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public SalesScript toEntity(CreateSalesScriptRequest request) {
        SalesScript.SalesScriptBuilder builder = SalesScript.builder()
                .name(request.getName())
                .description(request.getDescription())
                .type(request.getType())
                .industry(request.getIndustry())
                .targetPersona(request.getTargetPersona());

        if (request.getContent() != null) {
            builder.openingLines(request.getContent().getOpeningLines())
                    .discoveryQuestions(request.getContent().getDiscoveryQuestions())
                    .valuePropositions(request.getContent().getValuePropositions())
                    .objectionHandlers(request.getContent().getObjectionHandlers())
                    .closingLines(request.getContent().getClosingLines())
                    .voicemailScript(request.getContent().getVoicemailScript());
        }

        if (request.getVariables() != null) {
            builder.variables(request.getVariables());
        }

        return builder.build();
    }

    public void updateEntity(SalesScript entity, CreateSalesScriptRequest request) {
        if (request.getName() != null) entity.setName(request.getName());
        if (request.getDescription() != null) entity.setDescription(request.getDescription());
        if (request.getType() != null) entity.setType(request.getType());
        if (request.getIndustry() != null) entity.setIndustry(request.getIndustry());
        if (request.getTargetPersona() != null) entity.setTargetPersona(request.getTargetPersona());

        if (request.getContent() != null) {
            if (request.getContent().getOpeningLines() != null)
                entity.setOpeningLines(request.getContent().getOpeningLines());
            if (request.getContent().getDiscoveryQuestions() != null)
                entity.setDiscoveryQuestions(request.getContent().getDiscoveryQuestions());
            if (request.getContent().getValuePropositions() != null)
                entity.setValuePropositions(request.getContent().getValuePropositions());
            if (request.getContent().getObjectionHandlers() != null)
                entity.setObjectionHandlers(request.getContent().getObjectionHandlers());
            if (request.getContent().getClosingLines() != null)
                entity.setClosingLines(request.getContent().getClosingLines());
            if (request.getContent().getVoicemailScript() != null)
                entity.setVoicemailScript(request.getContent().getVoicemailScript());
        }

        if (request.getVariables() != null) entity.setVariables(request.getVariables());
    }
}
