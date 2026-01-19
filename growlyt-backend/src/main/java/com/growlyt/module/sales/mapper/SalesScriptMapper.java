package com.growlyt.module.sales.mapper;

import com.growlyt.module.sales.dto.CreateSalesScriptRequest;
import com.growlyt.module.sales.dto.SalesScriptResponse;
import com.growlyt.module.sales.entity.SalesScript;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
                .scriptType(entity.getScriptType())
                .scriptTypeDisplayName(entity.getScriptTypeEnum().getDisplayName())
                .openingLines(mapOpeningLines(entity.getOpeningLines()))
                .discoveryQuestions(entity.getDiscoveryQuestions())
                .valuePropositions(mapValuePropositions(entity.getValuePropositions()))
                .objectionHandlers(entity.getObjectionHandlers())
                .closingLines(entity.getClosingLines())
                .voicemailScript(entity.getVoicemailScript())
                .personalizationFields(entity.getPersonalizationFields())
                .industryVariants(entity.getIndustryVariants())
                .performance(SalesScriptResponse.PerformanceMetrics.builder()
                        .useCount(entity.getUseCount())
                        .avgCallDurationSeconds(entity.getAvgCallDurationSeconds())
                        .meetingConversionRate(entity.getMeetingConversionRate())
                        .build())
                .isActive(Boolean.TRUE.equals(entity.getIsActive()))
                .isDefault(Boolean.TRUE.equals(entity.getIsDefault()))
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
                .scriptType(request.getType())
                .isDefault(request.isDefault());

        if (request.getContent() != null) {
            builder.openingLines(convertToOpeningLinesEntity(request.getContent().getOpeningLines()))
                    .discoveryQuestions(request.getContent().getDiscoveryQuestions())
                    .valuePropositions(convertToValuePropsEntity(request.getContent().getValuePropositions()))
                    .objectionHandlers(request.getContent().getObjectionHandlers())
                    .closingLines(request.getContent().getClosingLines())
                    .voicemailScript(request.getContent().getVoicemailScript());
        }

        return builder.build();
    }

    public void updateEntity(SalesScript entity, CreateSalesScriptRequest request) {
        if (request.getName() != null) entity.setName(request.getName());
        if (request.getDescription() != null) entity.setDescription(request.getDescription());
        if (request.getType() != null) entity.setScriptType(request.getType());

        if (request.getContent() != null) {
            if (request.getContent().getOpeningLines() != null)
                entity.setOpeningLines(convertToOpeningLinesEntity(request.getContent().getOpeningLines()));
            if (request.getContent().getDiscoveryQuestions() != null)
                entity.setDiscoveryQuestions(request.getContent().getDiscoveryQuestions());
            if (request.getContent().getValuePropositions() != null)
                entity.setValuePropositions(convertToValuePropsEntity(request.getContent().getValuePropositions()));
            if (request.getContent().getObjectionHandlers() != null)
                entity.setObjectionHandlers(request.getContent().getObjectionHandlers());
            if (request.getContent().getClosingLines() != null)
                entity.setClosingLines(request.getContent().getClosingLines());
            if (request.getContent().getVoicemailScript() != null)
                entity.setVoicemailScript(request.getContent().getVoicemailScript());
        }
    }

    private List<SalesScriptResponse.OpeningLine> mapOpeningLines(List<Map<String, Object>> openingLines) {
        if (openingLines == null) return List.of();
        return openingLines.stream()
                .map(m -> SalesScriptResponse.OpeningLine.builder()
                        .text((String) m.get("text"))
                        .useWhen((String) m.get("useWhen"))
                        .build())
                .collect(Collectors.toList());
    }

    private List<SalesScriptResponse.ValueProposition> mapValuePropositions(List<Map<String, Object>> valueProps) {
        if (valueProps == null) return List.of();
        return valueProps.stream()
                .map(m -> SalesScriptResponse.ValueProposition.builder()
                        .point((String) m.get("point"))
                        .proof((String) m.get("proof"))
                        .build())
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> convertToOpeningLinesEntity(List<String> openingLines) {
        if (openingLines == null) return new ArrayList<>();
        return openingLines.stream()
                .map(text -> Map.<String, Object>of("text", text))
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> convertToValuePropsEntity(List<String> valueProps) {
        if (valueProps == null) return new ArrayList<>();
        return valueProps.stream()
                .map(point -> Map.<String, Object>of("point", point))
                .collect(Collectors.toList());
    }
}
