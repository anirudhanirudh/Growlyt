package com.growlyt.module.differentiation.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.entity.IndustryKeyword;
import com.growlyt.module.differentiation.entity.IndustryTemplate;
import com.growlyt.module.differentiation.entity.IndustryVertical;
import com.growlyt.module.differentiation.repository.IndustryKeywordRepository;
import com.growlyt.module.differentiation.repository.IndustryTemplateRepository;
import com.growlyt.module.differentiation.repository.IndustryVerticalRepository;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for industry verticals and templates management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IndustryService {

    private final IndustryVerticalRepository industryVerticalRepository;
    private final IndustryTemplateRepository industryTemplateRepository;
    private final IndustryKeywordRepository industryKeywordRepository;
    private final AuditService auditService;

    /**
     * List all active industries.
     */
    @Transactional(readOnly = true)
    public List<IndustryVerticalResponse> listIndustries() {
        List<IndustryVertical> industries = industryVerticalRepository.findByIsActiveTrueOrderByNameAsc();
        return industries.stream()
                .map(this::mapToVerticalResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get industry by ID.
     */
    @Transactional(readOnly = true)
    public IndustryVerticalResponse getIndustry(UUID industryId) {
        IndustryVertical industry = industryVerticalRepository.findById(industryId)
                .orElseThrow(() -> new ResourceNotFoundException("IndustryVertical", "id", industryId));
        return mapToVerticalResponse(industry);
    }

    /**
     * Get industry by code.
     */
    @Transactional(readOnly = true)
    public IndustryVerticalResponse getIndustryByCode(String code) {
        IndustryVertical industry = industryVerticalRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("IndustryVertical", "code", code));
        return mapToVerticalResponse(industry);
    }

    /**
     * List templates for an industry.
     */
    @Transactional(readOnly = true)
    public List<IndustryTemplateResponse> listTemplates(UUID industryId, String templateType, String search, Pageable pageable) {
        // Verify industry exists
        if (!industryVerticalRepository.existsById(industryId)) {
            throw new ResourceNotFoundException("IndustryVertical", "id", industryId);
        }

        Page<IndustryTemplate> templates;
        if (search != null && !search.isBlank()) {
            templates = industryTemplateRepository.searchByIndustryId(industryId, search, pageable);
        } else if (templateType != null && !templateType.isBlank()) {
            List<IndustryTemplate> list = industryTemplateRepository
                    .findByIndustry_IdAndTemplateTypeAndIsActiveTrue(industryId, templateType);
            return list.stream().map(this::mapToTemplateResponse).collect(Collectors.toList());
        } else {
            templates = industryTemplateRepository.findByIndustry_IdAndIsActiveTrue(industryId, pageable);
        }

        return templates.getContent().stream()
                .map(this::mapToTemplateResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get a specific template.
     */
    @Transactional(readOnly = true)
    public IndustryTemplateResponse getTemplate(UUID industryId, UUID templateId) {
        IndustryTemplate template = industryTemplateRepository.findById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("IndustryTemplate", "id", templateId));

        if (!template.getIndustry().getId().equals(industryId)) {
            throw new ResourceNotFoundException("IndustryTemplate", "id", templateId);
        }

        return mapToTemplateResponse(template);
    }

    /**
     * Use a template to create a content brief.
     */
    @Transactional
    public Map<String, Object> useTemplate(UUID industryId, UUID templateId, UseTemplateRequest request, UUID userId) {
        IndustryTemplate template = industryTemplateRepository.findById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("IndustryTemplate", "id", templateId));

        if (!template.getIndustry().getId().equals(industryId)) {
            throw new ResourceNotFoundException("IndustryTemplate", "id", templateId);
        }

        // Increment usage count
        industryTemplateRepository.incrementUsageCount(templateId);

        // Process template variables
        String processedTitle = processTemplateVariables(template.getTitleTemplate(), request.getVariableValues());
        Map<String, Object> processedOutline = template.getOutlineTemplate();

        // Audit log
        auditService.logAsync("IndustryTemplate", templateId, "USE", userId.toString(),
                Map.of("websiteId", request.getWebsiteId().toString()));

        log.info("Template {} used by user {} for website {}", templateId, userId, request.getWebsiteId());

        return Map.of(
                "templateId", templateId,
                "processedTitle", processedTitle,
                "outline", processedOutline,
                "suggestedWordCount", template.getSuggestedWordCount(),
                "targetKeyword", request.getTargetKeyword() != null ? request.getTargetKeyword() : "",
                "generateImmediately", request.getGenerateImmediately() != null ? request.getGenerateImmediately() : false
        );
    }

    /**
     * Get seed keywords for an industry.
     */
    @Transactional(readOnly = true)
    public List<IndustryKeywordResponse> getIndustryKeywords(UUID industryId, Integer minVolume, Integer maxDifficulty, Pageable pageable) {
        // Verify industry exists
        if (!industryVerticalRepository.existsById(industryId)) {
            throw new ResourceNotFoundException("IndustryVertical", "id", industryId);
        }

        List<IndustryKeyword> keywords;
        if (minVolume != null || maxDifficulty != null) {
            keywords = industryKeywordRepository.findFilteredKeywords(
                    industryId,
                    minVolume != null ? minVolume : 0,
                    maxDifficulty != null ? maxDifficulty : 100,
                    pageable
            );
        } else {
            keywords = industryKeywordRepository.findByIndustry_IdOrderBySearchVolumeDesc(industryId);
            if (pageable.getPageSize() > 0 && keywords.size() > pageable.getPageSize()) {
                keywords = keywords.subList(0, Math.min(pageable.getPageSize(), keywords.size()));
            }
        }

        return keywords.stream()
                .map(this::mapToKeywordResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get popular templates.
     */
    @Transactional(readOnly = true)
    public List<IndustryTemplateResponse> getPopularTemplates(UUID industryId, int limit) {
        List<IndustryTemplate> templates = industryTemplateRepository
                .findPopularByIndustryId(industryId, PageRequest.of(0, limit));
        return templates.stream()
                .map(this::mapToTemplateResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get featured templates.
     */
    @Transactional(readOnly = true)
    public List<IndustryTemplateResponse> getFeaturedTemplates(UUID industryId) {
        List<IndustryTemplate> templates = industryTemplateRepository
                .findByIndustry_IdAndIsFeaturedTrueAndIsActiveTrue(industryId);
        return templates.stream()
                .map(this::mapToTemplateResponse)
                .collect(Collectors.toList());
    }

    // Helper methods

    private String processTemplateVariables(String template, Map<String, String> variables) {
        if (template == null || variables == null) {
            return template;
        }

        String result = template;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return result;
    }

    private IndustryVerticalResponse mapToVerticalResponse(IndustryVertical industry) {
        return IndustryVerticalResponse.builder()
                .id(industry.getId())
                .code(industry.getCode())
                .name(industry.getName())
                .description(industry.getDescription())
                .icon(industry.getIcon())
                .isActive(industry.getIsActive())
                .defaultTone(industry.getDefaultTone())
                .defaultContentLength(industry.getDefaultContentLength())
                .complianceRequirements(industry.getComplianceRequirements())
                .seedKeywords(industry.getSeedKeywords())
                .organizationCount(industry.getOrganizationCount())
                .templateCount(industry.getTemplateCount())
                .createdAt(industry.getCreatedAt())
                .updatedAt(industry.getUpdatedAt())
                .build();
    }

    private IndustryTemplateResponse mapToTemplateResponse(IndustryTemplate template) {
        return IndustryTemplateResponse.builder()
                .id(template.getId())
                .industryId(template.getIndustry().getId())
                .industryName(template.getIndustry().getName())
                .name(template.getName())
                .description(template.getDescription())
                .templateType(template.getTemplateType())
                .titleTemplate(template.getTitleTemplate())
                .outlineTemplate(template.getOutlineTemplate())
                .contentTemplate(template.getContentTemplate())
                .metaTitleTemplate(template.getMetaTitleTemplate())
                .metaDescriptionTemplate(template.getMetaDescriptionTemplate())
                .variables(template.getVariables())
                .targetKeywordPattern(template.getTargetKeywordPattern())
                .suggestedWordCount(template.getSuggestedWordCount())
                .suggestedHeadings(template.getSuggestedHeadings())
                .usageCount(template.getUsageCount())
                .avgSeoScore(template.getAvgSeoScore())
                .avgTrafficGenerated(template.getAvgTrafficGenerated())
                .isFeatured(template.getIsFeatured())
                .isActive(template.getIsActive())
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .build();
    }

    private IndustryKeywordResponse mapToKeywordResponse(IndustryKeyword keyword) {
        return IndustryKeywordResponse.builder()
                .id(keyword.getId())
                .industryId(keyword.getIndustry().getId())
                .keyword(keyword.getKeyword())
                .searchVolume(keyword.getSearchVolume())
                .keywordDifficulty(keyword.getKeywordDifficulty())
                .cpc(keyword.getCpc())
                .intent(keyword.getIntent())
                .funnelStage(keyword.getFunnelStage())
                .contentTypeSuggestion(keyword.getContentTypeSuggestion())
                .seasonalTrend(keyword.getSeasonalTrend())
                .isVerified(keyword.getIsVerified())
                .createdAt(keyword.getCreatedAt())
                .build();
    }
}
