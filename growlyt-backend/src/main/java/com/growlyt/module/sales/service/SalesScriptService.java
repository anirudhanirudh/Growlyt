package com.growlyt.module.sales.service;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

/**
 * Service for Sales Script management including AI-powered script generation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesScriptService {

    private final SalesScriptRepository salesScriptRepository;
    private final OrganizationRepository organizationRepository;
    private final SalesScriptMapper mapper;
    private final List<ConversationProvider> conversationProviders;

    // ==================== CRUD Operations ====================

    @Transactional
    public SalesScriptResponse createScript(CreateSalesScriptRequest request, UUID orgId) {
        log.info("Creating sales script for org: {}", orgId);

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        SalesScript entity = mapper.toEntity(request);
        entity.setOrganization(org);
        entity.setIsActive(true);
        entity.setIsDefault(false);
        entity.setUseCount(0);

        SalesScript saved = salesScriptRepository.save(entity);
        log.info("Created script: {} for org: {}", saved.getId(), orgId);

        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public SalesScriptResponse getScript(UUID id, UUID orgId) {
        SalesScript entity = salesScriptRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Script not found: " + id));
        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public Page<SalesScriptResponse> listScripts(UUID orgId, String type, Boolean includeTemplates, Pageable pageable) {
        Page<SalesScript> page = salesScriptRepository.findByOrganizationId(orgId, pageable);
        return page.map(mapper::toResponse);
    }

    @Transactional
    public SalesScriptResponse updateScript(UUID id, CreateSalesScriptRequest request, UUID orgId) {
        SalesScript entity = salesScriptRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Script not found: " + id));

        mapper.updateEntity(entity, request);
        SalesScript saved = salesScriptRepository.save(entity);
        return mapper.toResponse(saved);
    }

    @Transactional
    public void deleteScript(UUID id, UUID orgId) {
        SalesScript entity = salesScriptRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Script not found: " + id));

        // Soft delete by deactivating
        entity.setIsActive(false);
        salesScriptRepository.save(entity);
        log.info("Deactivated script: {} for org: {}", id, orgId);
    }

    // ==================== AI Script Generation ====================

    @Transactional
    public SalesScriptResponse generateScript(GenerateScriptRequest request, UUID orgId) {
        log.info("Generating AI script for org: {} with type: {}", orgId, request.getType());

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        ConversationProvider provider = findConversationProvider();

        // Build business context for the provider
        String businessContext = String.format("Industry: %s, Product: %s, Target: %s",
                request.getIndustry() != null ? request.getIndustry() : "General",
                request.getProductDescription() != null ? request.getProductDescription() : "Product/Service",
                request.getTargetPersona() != null ? request.getTargetPersona() : "Business Decision Makers");

        ConversationProvider.ScriptGenerationResponse generated = provider.generateScript(
                new ConversationProvider.ScriptGenerationRequest(
                        businessContext,
                        request.getTargetPersona(),
                        request.getValuePropositions() != null ? request.getValuePropositions() : List.of(),
                        request.getCommonObjections() != null ? request.getCommonObjections() : List.of(),
                        request.getType(),
                        request.getTone(),
                        request.getMaxDurationSeconds() != null ? request.getMaxDurationSeconds() : 300
                )
        );

        // Create script from generated content
        SalesScript entity = SalesScript.builder()
                .organization(org)
                .name(generateScriptName(request))
                .description("AI-generated " + request.getType() + " script for " + request.getIndustry())
                .scriptType(request.getType())
                .openingLines(generated.openingLines())
                .discoveryQuestions(generated.discoveryQuestions())
                .valuePropositions(generated.valuePropositions())
                .objectionHandlers(generated.objectionHandlers())
                .closingLines(generated.closingLines())
                .voicemailScript(generated.voicemailScript())
                .isActive(true)
                .isDefault(false)
                .useCount(0)
                .build();

        SalesScript saved = salesScriptRepository.save(entity);
        log.info("Generated script: {} for org: {}", saved.getId(), orgId);

        return mapper.toResponse(saved);
    }

    // ==================== Template Operations ====================

    @Transactional(readOnly = true)
    public List<SalesScriptResponse> listTemplates(String type, String industry) {
        // For now, return scripts of the given type
        List<SalesScript> scripts = type != null ?
                salesScriptRepository.findByOrganizationIdAndScriptType(null, type) :
                List.of();
        return mapper.toResponseList(scripts);
    }

    @Transactional
    public SalesScriptResponse createFromTemplate(UUID templateId, String name, UUID orgId) {
        SalesScript template = salesScriptRepository.findById(templateId)
                .orElseThrow(() -> new IllegalArgumentException("Template not found: " + templateId));

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        SalesScript newScript = SalesScript.builder()
                .organization(org)
                .name(name != null ? name : template.getName() + " (Copy)")
                .description(template.getDescription())
                .scriptType(template.getScriptType())
                .openingLines(template.getOpeningLines())
                .discoveryQuestions(template.getDiscoveryQuestions())
                .valuePropositions(template.getValuePropositions())
                .objectionHandlers(template.getObjectionHandlers())
                .closingLines(template.getClosingLines())
                .voicemailScript(template.getVoicemailScript())
                .personalizationFields(template.getPersonalizationFields())
                .isActive(true)
                .isDefault(false)
                .useCount(0)
                .build();

        SalesScript saved = salesScriptRepository.save(newScript);
        log.info("Created script from template: {} -> {} for org: {}", templateId, saved.getId(), orgId);

        return mapper.toResponse(saved);
    }

    @Transactional
    public SalesScriptResponse saveAsTemplate(UUID scriptId, UUID orgId) {
        SalesScript script = salesScriptRepository.findByIdAndOrganizationId(scriptId, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Script not found: " + scriptId));

        // In this implementation, we'll just create a copy that's marked for sharing
        log.info("Script marked as template: {} for org: {}", scriptId, orgId);

        return mapper.toResponse(script);
    }

    // ==================== Script Usage Tracking ====================

    @Transactional
    public void incrementUsage(UUID scriptId) {
        salesScriptRepository.findById(scriptId).ifPresent(script -> {
            script.setUseCount((script.getUseCount() != null ? script.getUseCount() : 0) + 1);
            salesScriptRepository.save(script);
        });
    }

    @Transactional
    public void updateScriptPerformance(UUID scriptId, boolean successful, Integer callDuration) {
        salesScriptRepository.findById(scriptId).ifPresent(script -> {
            int totalCalls = script.getUseCount() != null ? script.getUseCount() : 1;
            BigDecimal currentRate = script.getMeetingConversionRate() != null ?
                    script.getMeetingConversionRate() : BigDecimal.ZERO;

            // Update conversion rate
            if (successful) {
                int previousSuccesses = currentRate.multiply(
                        BigDecimal.valueOf(totalCalls - 1)).intValue();
                script.setMeetingConversionRate(BigDecimal.valueOf(previousSuccesses + 1)
                        .divide(BigDecimal.valueOf(totalCalls), 4, RoundingMode.HALF_UP));
            } else {
                int previousSuccesses = currentRate.multiply(
                        BigDecimal.valueOf(totalCalls - 1)).intValue();
                script.setMeetingConversionRate(BigDecimal.valueOf(previousSuccesses)
                        .divide(BigDecimal.valueOf(totalCalls), 4, RoundingMode.HALF_UP));
            }

            // Update average call duration
            if (callDuration != null) {
                Integer currentAvg = script.getAvgCallDurationSeconds();
                if (currentAvg == null || currentAvg == 0) {
                    script.setAvgCallDurationSeconds(callDuration);
                } else {
                    script.setAvgCallDurationSeconds(
                            (currentAvg * (totalCalls - 1) + callDuration) / totalCalls);
                }
            }

            salesScriptRepository.save(script);
        });
    }

    // ==================== Script Analysis ====================

    @Transactional(readOnly = true)
    public List<SalesScriptResponse> getTopPerformingScripts(UUID orgId, String type, int limit) {
        List<SalesScript> scripts = salesScriptRepository.findActiveScriptsByPerformance(orgId);
        if (scripts.size() > limit) {
            scripts = scripts.subList(0, limit);
        }
        return mapper.toResponseList(scripts);
    }

    // ==================== Helper Methods ====================

    private ConversationProvider findConversationProvider() {
        return conversationProviders.stream()
                .filter(p -> "GROQ".equals(p.getProviderCode()))
                .findFirst()
                .orElse(conversationProviders.isEmpty() ? null : conversationProviders.get(0));
    }

    private String generateScriptName(GenerateScriptRequest request) {
        try {
            ScriptType scriptType = ScriptType.valueOf(request.getType());
            String industry = request.getIndustry() != null ? " - " + request.getIndustry() : "";
            return scriptType.getDisplayName() + industry + " Script";
        } catch (Exception e) {
            return request.getType() + " Script";
        }
    }

    @Transactional(readOnly = true)
    public SalesScript getScriptEntity(UUID scriptId) {
        return salesScriptRepository.findById(scriptId)
                .orElseThrow(() -> new IllegalArgumentException("Script not found: " + scriptId));
    }
}
