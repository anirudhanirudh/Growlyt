package com.growlyt.module.sales.mapper;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.entity.SalesLead;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Mapper for SalesLead entity to DTOs.
 */
@Component
public class SalesLeadMapper {

    public SalesLeadResponse toResponse(SalesLead entity) {
        if (entity == null) return null;

        return SalesLeadResponse.builder()
                .id(entity.getId())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .fullName(entity.getFullName())
                .company(entity.getCompany())
                .jobTitle(entity.getJobTitle())
                .emailValidation(mapEmailValidation(entity))
                .phoneValidation(mapPhoneValidation(entity))
                .enrichmentStatus(entity.getEnrichmentStatus())
                .enrichment(mapEnrichment(entity))
                .scoring(mapScoring(entity))
                .status(entity.getStatus())
                .statusDisplayName(entity.getStatusEnum().getDisplayName())
                .statusChangedAt(entity.getStatusChangedAt())
                .outreach(mapOutreach(entity))
                .assignedAgentId(entity.getAssignedAgentId())
                .assignedUserId(entity.getAssignedUser() != null ? entity.getAssignedUser().getId() : null)
                .assignedUserName(entity.getAssignedUser() != null ? entity.getAssignedUser().getFullName() : null)
                .source(entity.getSource())
                .sourceDetails(entity.getSourceDetails())
                .customFields(entity.getCustomFields())
                .tags(entity.getTags())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<SalesLeadResponse> toResponseList(List<SalesLead> entities) {
        return entities.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public SalesLead toEntity(CreateSalesLeadRequest request) {
        return SalesLead.builder()
                .email(request.getEmail())
                .phone(request.getPhone())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .company(request.getCompany())
                .jobTitle(request.getJobTitle())
                .source(request.getSource())
                .sourceDetails(request.getSourceDetails())
                .customFields(request.getCustomFields())
                .tags(request.getTags())
                .assignedAgentId(request.getAssignedAgentId())
                .build();
    }

    private SalesLeadResponse.ValidationInfo mapEmailValidation(SalesLead entity) {
        Map<String, Object> details = entity.getEmailValidationDetails();
        return SalesLeadResponse.ValidationInfo.builder()
                .status(entity.getEmailValidation())
                .deliverable(getBoolean(details, "deliverable", false))
                .format(getString(details, "format", null))
                .mxRecords(getBoolean(details, "mxRecords", false))
                .disposable(getBoolean(details, "disposable", false))
                .role(getBoolean(details, "role", false))
                .catchAll(getBoolean(details, "catchAll", false))
                .provider(getString(details, "provider", null))
                .build();
    }

    private SalesLeadResponse.ValidationInfo mapPhoneValidation(SalesLead entity) {
        Map<String, Object> details = entity.getPhoneValidationDetails();
        return SalesLeadResponse.ValidationInfo.builder()
                .status(entity.getPhoneValidation())
                .type(entity.getPhoneType())
                .carrier(getString(details, "carrier", null))
                .lineType(getString(details, "lineType", null))
                .countryCode(getString(details, "countryCode", null))
                .formatted(getString(details, "formatted", null))
                .build();
    }

    private SalesLeadResponse.EnrichmentData mapEnrichment(SalesLead entity) {
        if (!"ENRICHED".equals(entity.getEnrichmentStatus())) {
            return null;
        }

        Map<String, Object> data = entity.getEnrichedData();
        return SalesLeadResponse.EnrichmentData.builder()
                .person(SalesLeadResponse.EnrichmentData.PersonInfo.builder()
                        .fullName(entity.getFullName())
                        .linkedinUrl(entity.getLinkedinUrl())
                        .title(entity.getJobTitle())
                        .seniority(getString(data, "seniority", null))
                        .department(getString(data, "department", null))
                        .build())
                .company(SalesLeadResponse.EnrichmentData.CompanyInfo.builder()
                        .name(entity.getCompany())
                        .industry(entity.getCompanyIndustry())
                        .size(entity.getCompanySize())
                        .revenue(entity.getCompanyRevenue())
                        .build())
                .build();
    }

    private SalesLeadResponse.ScoringInfo mapScoring(SalesLead entity) {
        return SalesLeadResponse.ScoringInfo.builder()
                .fitScore(entity.getFitScore())
                .intentScore(entity.getIntentScore())
                .timingScore(entity.getTimingScore())
                .totalScore(entity.getTotalScore())
                .priority(entity.getPriority())
                .conversionProbability(entity.getConversionProbability())
                .predictedDealValue(entity.getPredictedDealValue())
                .bestContactTime(entity.getBestContactTime())
                .bestChannel(entity.getBestContactChannel())
                .build();
    }

    private SalesLeadResponse.OutreachInfo mapOutreach(SalesLead entity) {
        return SalesLeadResponse.OutreachInfo.builder()
                .callAttempts(entity.getCallAttempts())
                .emailAttempts(entity.getEmailAttempts())
                .smsAttempts(entity.getSmsAttempts())
                .lastContactedAt(entity.getLastContactedAt())
                .nextContactAt(entity.getNextContactAt())
                .build();
    }

    private String getString(Map<String, Object> map, String key, String defaultValue) {
        if (map == null || !map.containsKey(key)) return defaultValue;
        Object value = map.get(key);
        return value != null ? value.toString() : defaultValue;
    }

    private boolean getBoolean(Map<String, Object> map, String key, boolean defaultValue) {
        if (map == null || !map.containsKey(key)) return defaultValue;
        Object value = map.get(key);
        if (value instanceof Boolean) return (Boolean) value;
        return defaultValue;
    }
}
