package com.growlyt.module.sales.service;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.entity.SalesScript;
import com.growlyt.module.sales.entity.ScriptType;
import com.growlyt.module.sales.mapper.SalesScriptMapper;
import com.growlyt.module.sales.provider.ConversationProvider;
import com.growlyt.module.sales.repository.SalesScriptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Service for Sales Script management including AI-powered script generation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesScriptService {

    private final SalesScriptRepository salesScriptRepository;
    private final SalesScriptMapper mapper;
    private final List<ConversationProvider> conversationProviders;

    // ==================== CRUD Operations ====================

    @Transactional
    public SalesScriptResponse createScript(CreateSalesScriptRequest request, Long orgId) {
        log.info("Creating sales script for org: {}", orgId);

        SalesScript entity = mapper.toEntity(request);
        entity.setOrganizationId(orgId);
        entity.setIsActive(true);
        entity.setIsTemplate(false);
        entity.setTimesUsed(0);

        SalesScript saved = salesScriptRepository.save(entity);
        log.info("Created script: {} for org: {}", saved.getId(), orgId);

        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public SalesScriptResponse getScript(Long id, Long orgId) {
        SalesScript entity = salesScriptRepository.findById(id)
                .filter(s -> s.getOrganizationId().equals(orgId) || Boolean.TRUE.equals(s.getIsTemplate()))
                .orElseThrow(() -> new IllegalArgumentException("Script not found: " + id));
        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public Page<SalesScriptResponse> listScripts(Long orgId, String type, Boolean includeTemplates, Pageable pageable) {
        Page<SalesScript> page;

        if (type != null) {
            page = salesScriptRepository.findByOrganizationIdAndType(orgId, type, pageable);
        } else if (Boolean.TRUE.equals(includeTemplates)) {
            page = salesScriptRepository.findByOrganizationIdOrIsTemplateTrue(orgId, pageable);
        } else {
            page = salesScriptRepository.findByOrganizationId(orgId, pageable);
        }

        return page.map(mapper::toResponse);
    }

    @Transactional
    public SalesScriptResponse updateScript(Long id, CreateSalesScriptRequest request, Long orgId) {
        SalesScript entity = salesScriptRepository.findById(id)
                .filter(s -> s.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Script not found: " + id));

        mapper.updateEntity(entity, request);
        SalesScript saved = salesScriptRepository.save(entity);
        return mapper.toResponse(saved);
    }

    @Transactional
    public void deleteScript(Long id, Long orgId) {
        SalesScript entity = salesScriptRepository.findById(id)
                .filter(s -> s.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Script not found: " + id));

        // Soft delete by deactivating
        entity.setIsActive(false);
        salesScriptRepository.save(entity);
        log.info("Deactivated script: {} for org: {}", id, orgId);
    }

    // ==================== AI Script Generation ====================

    @Transactional
    public SalesScriptResponse generateScript(GenerateScriptRequest request, Long orgId) {
        log.info("Generating AI script for org: {} with type: {}", orgId, request.getType());

        ConversationProvider provider = findConversationProvider();

        ConversationProvider.ScriptGenerationResponse generated = provider.generateScript(
                new ConversationProvider.ScriptGenerationRequest(
                        request.getType(),
                        request.getIndustry(),
                        request.getTargetPersona(),
                        request.getProductDescription(),
                        request.getValuePropositions(),
                        request.getCommonObjections(),
                        request.getTone()
                )
        );

        // Create script from generated content
        SalesScript entity = SalesScript.builder()
                .organizationId(orgId)
                .name(generateScriptName(request))
                .description("AI-generated " + request.getType() + " script for " + request.getIndustry())
                .type(request.getType())
                .industry(request.getIndustry())
                .targetPersona(request.getTargetPersona())
                .openingLines(generated.openingLines())
                .discoveryQuestions(generated.discoveryQuestions())
                .valuePropositions(generated.valuePoints())
                .objectionHandlers(generated.objectionHandlers())
                .closingLines(generated.closingLines())
                .voicemailScript(generated.voicemailScript())
                .isActive(true)
                .isTemplate(false)
                .timesUsed(0)
                .build();

        SalesScript saved = salesScriptRepository.save(entity);
        log.info("Generated script: {} for org: {}", saved.getId(), orgId);

        return mapper.toResponse(saved);
    }

    // ==================== Template Operations ====================

    @Transactional(readOnly = true)
    public List<SalesScriptResponse> listTemplates(String type, String industry) {
        List<SalesScript> templates;

        if (type != null && industry != null) {
            templates = salesScriptRepository.findTemplatesByTypeAndIndustry(type, industry);
        } else if (type != null) {
            templates = salesScriptRepository.findTemplatesByType(type);
        } else {
            templates = salesScriptRepository.findAllTemplates();
        }

        return mapper.toResponseList(templates);
    }

    @Transactional
    public SalesScriptResponse createFromTemplate(Long templateId, String name, Long orgId) {
        SalesScript template = salesScriptRepository.findById(templateId)
                .filter(s -> Boolean.TRUE.equals(s.getIsTemplate()))
                .orElseThrow(() -> new IllegalArgumentException("Template not found: " + templateId));

        SalesScript newScript = SalesScript.builder()
                .organizationId(orgId)
                .name(name != null ? name : template.getName() + " (Copy)")
                .description(template.getDescription())
                .type(template.getType())
                .industry(template.getIndustry())
                .targetPersona(template.getTargetPersona())
                .openingLines(template.getOpeningLines())
                .discoveryQuestions(template.getDiscoveryQuestions())
                .valuePropositions(template.getValuePropositions())
                .objectionHandlers(template.getObjectionHandlers())
                .closingLines(template.getClosingLines())
                .voicemailScript(template.getVoicemailScript())
                .variables(template.getVariables())
                .isActive(true)
                .isTemplate(false)
                .timesUsed(0)
                .build();

        SalesScript saved = salesScriptRepository.save(newScript);
        log.info("Created script from template: {} -> {} for org: {}", templateId, saved.getId(), orgId);

        return mapper.toResponse(saved);
    }

    @Transactional
    public SalesScriptResponse saveAsTemplate(Long scriptId, Long orgId) {
        SalesScript script = salesScriptRepository.findById(scriptId)
                .filter(s -> s.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Script not found: " + scriptId));

        script.setIsTemplate(true);
        SalesScript saved = salesScriptRepository.save(script);
        log.info("Script saved as template: {} for org: {}", scriptId, orgId);

        return mapper.toResponse(saved);
    }

    // ==================== Script Usage Tracking ====================

    @Transactional
    public void incrementUsage(Long scriptId) {
        salesScriptRepository.findById(scriptId).ifPresent(script -> {
            script.setTimesUsed(script.getTimesUsed() + 1);
            salesScriptRepository.save(script);
        });
    }

    @Transactional
    public void updateScriptPerformance(Long scriptId, boolean successful, Integer callDuration) {
        salesScriptRepository.findById(scriptId).ifPresent(script -> {
            int totalCalls = script.getTimesUsed();
            java.math.BigDecimal currentRate = script.getSuccessRate() != null ?
                    script.getSuccessRate() : java.math.BigDecimal.ZERO;

            // Update success rate
            if (successful) {
                int previousSuccesses = currentRate.multiply(
                        java.math.BigDecimal.valueOf(totalCalls - 1)).intValue();
                script.setSuccessRate(java.math.BigDecimal.valueOf(previousSuccesses + 1)
                        .divide(java.math.BigDecimal.valueOf(totalCalls), 4,
                                java.math.RoundingMode.HALF_UP));
            } else {
                int previousSuccesses = currentRate.multiply(
                        java.math.BigDecimal.valueOf(totalCalls - 1)).intValue();
                script.setSuccessRate(java.math.BigDecimal.valueOf(previousSuccesses)
                        .divide(java.math.BigDecimal.valueOf(totalCalls), 4,
                                java.math.RoundingMode.HALF_UP));
            }

            // Update average call duration
            if (callDuration != null) {
                Integer currentAvg = script.getAvgCallDuration();
                if (currentAvg == null || currentAvg == 0) {
                    script.setAvgCallDuration(callDuration);
                } else {
                    script.setAvgCallDuration(
                            (currentAvg * (totalCalls - 1) + callDuration) / totalCalls);
                }
            }

            salesScriptRepository.save(script);
        });
    }

    // ==================== Script Analysis ====================

    @Transactional(readOnly = true)
    public List<SalesScriptResponse> getTopPerformingScripts(Long orgId, String type, int limit) {
        List<SalesScript> scripts = salesScriptRepository.findTopPerformers(orgId, type, Pageable.ofSize(limit));
        return mapper.toResponseList(scripts);
    }

    // ==================== Helper Methods ====================

    private ConversationProvider findConversationProvider() {
        return conversationProviders.stream()
                .filter(p -> "GROQ".equals(p.getProviderCode()))
                .findFirst()
                .orElse(conversationProviders.get(0));
    }

    private String generateScriptName(GenerateScriptRequest request) {
        String typeName = ScriptType.valueOf(request.getType()).getDisplayName();
        String industry = request.getIndustry() != null ? " - " + request.getIndustry() : "";
        return typeName + industry + " Script";
    }

    @Transactional(readOnly = true)
    public SalesScript getScriptEntity(Long scriptId) {
        return salesScriptRepository.findById(scriptId)
                .orElseThrow(() -> new IllegalArgumentException("Script not found: " + scriptId));
    }
}
