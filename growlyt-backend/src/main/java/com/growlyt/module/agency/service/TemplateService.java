package com.growlyt.module.agency.service;

import com.growlyt.common.exception.*;
import com.growlyt.module.agency.dto.*;
import com.growlyt.module.agency.entity.*;
import com.growlyt.module.agency.repository.*;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Service for template management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TemplateService {

    private final AgencyRepository agencyRepository;
    private final AgencyClientRepository clientRepository;
    private final AgencyTemplateRepository templateRepository;
    private final TemplateApplicationRepository applicationRepository;
    private final AgencyAuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    /**
     * List templates for an agency.
     */
    @Transactional(readOnly = true)
    public Page<TemplateResponse> listTemplates(UUID organizationId, String type, String search, Pageable pageable) {
        Agency agency = getAgencyByOrganization(organizationId);

        Page<AgencyTemplate> templates;
        if (search != null && !search.isBlank()) {
            templates = templateRepository.searchByNameOrDescription(agency.getId(), search.trim(), pageable);
        } else if (type != null && !type.isBlank()) {
            templates = templateRepository.findByAgencyIdAndTemplateType(agency.getId(), type, pageable);
        } else {
            templates = templateRepository.findByAgencyId(agency.getId(), pageable);
        }

        return templates.map(this::mapToResponse);
    }

    /**
     * Get template by ID.
     */
    @Transactional(readOnly = true)
    public TemplateResponse getTemplate(UUID organizationId, UUID templateId) {
        Agency agency = getAgencyByOrganization(organizationId);

        AgencyTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("Template", "id", templateId));

        if (!template.getAgency().getId().equals(agency.getId()) && !template.getIsPublic()) {
            throw new ForbiddenException("Template does not belong to this agency");
        }

        return mapToResponse(template);
    }

    /**
     * Create a new template.
     */
    @Transactional
    public TemplateResponse createTemplate(UUID organizationId, UUID userId, CreateTemplateRequest request) {
        Agency agency = getAgencyByOrganization(organizationId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Check for duplicate name
        if (templateRepository.existsByAgencyIdAndName(agency.getId(), request.getName())) {
            throw new ConflictException("Template with this name already exists");
        }

        // Validate template type
        try {
            AgencyTemplate.TemplateType.fromValue(request.getType());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid template type: " + request.getType());
        }

        AgencyTemplate template = AgencyTemplate.builder()
                .agency(agency)
                .templateType(request.getType())
                .name(request.getName())
                .description(request.getDescription())
                .industry(request.getIndustry())
                .templateData(request.getTemplateData())
                .isPublic(Boolean.TRUE.equals(request.getIsPublic()))
                .createdBy(user)
                .build();

        template = templateRepository.save(template);

        auditService.logAsync("AgencyTemplate", template.getId(), "CREATE", null,
                Map.of("name", template.getName(), "type", template.getTemplateType()));

        log.info("Template created: {} for agency: {}", template.getId(), agency.getId());

        return mapToResponse(template);
    }

    /**
     * Update a template.
     */
    @Transactional
    public TemplateResponse updateTemplate(UUID organizationId, UUID templateId, CreateTemplateRequest request) {
        Agency agency = getAgencyByOrganization(organizationId);

        AgencyTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("Template", "id", templateId));

        if (!template.getAgency().getId().equals(agency.getId())) {
            throw new ForbiddenException("Template does not belong to this agency");
        }

        // Check for duplicate name
        if (request.getName() != null && !request.getName().equals(template.getName()) &&
            templateRepository.existsByAgencyIdAndName(agency.getId(), request.getName())) {
            throw new ConflictException("Template with this name already exists");
        }

        if (request.getType() != null) {
            template.setTemplateType(request.getType());
        }
        if (request.getName() != null) {
            template.setName(request.getName());
        }
        if (request.getDescription() != null) {
            template.setDescription(request.getDescription());
        }
        if (request.getIndustry() != null) {
            template.setIndustry(request.getIndustry());
        }
        if (request.getTemplateData() != null) {
            template.setTemplateData(request.getTemplateData());
            template.incrementVersion();
        }
        if (request.getIsPublic() != null) {
            template.setIsPublic(request.getIsPublic());
        }

        template = templateRepository.save(template);

        auditService.logAsync("AgencyTemplate", template.getId(), "UPDATE", null,
                Map.of("name", template.getName()));

        return mapToResponse(template);
    }

    /**
     * Delete a template.
     */
    @Transactional
    public void deleteTemplate(UUID organizationId, UUID templateId) {
        Agency agency = getAgencyByOrganization(organizationId);

        AgencyTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("Template", "id", templateId));

        if (!template.getAgency().getId().equals(agency.getId())) {
            throw new ForbiddenException("Template does not belong to this agency");
        }

        // Check if template is in use
        long usageCount = applicationRepository.countByTemplateId(templateId);
        if (usageCount > 0) {
            throw new BusinessException("TEMPLATE_IN_USE",
                    "Template has been applied to " + usageCount + " clients. Remove applications first.");
        }

        templateRepository.delete(template);

        auditService.logAsync("AgencyTemplate", templateId, "DELETE", null,
                Map.of("name", template.getName()));

        log.info("Template deleted: {} from agency: {}", templateId, agency.getId());
    }

    /**
     * Apply template to clients.
     */
    @Transactional
    public List<TemplateApplicationResult> applyTemplate(UUID organizationId, UUID templateId, UUID userId,
                                                          ApplyTemplateRequest request, String ipAddress, String userAgent) {
        Agency agency = getAgencyByOrganization(organizationId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        AgencyTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("Template", "id", templateId));

        if (!template.getAgency().getId().equals(agency.getId()) && !template.getIsPublic()) {
            throw new ForbiddenException("Template does not belong to this agency");
        }

        List<TemplateApplicationResult> results = new ArrayList<>();

        for (UUID clientId : request.getClientIds()) {
            TemplateApplicationResult result = applyTemplateToClient(
                    template, clientId, user, request.getCustomizations(),
                    request.getOverwriteExisting(), agency, ipAddress, userAgent);
            results.add(result);
        }

        // Increment usage count
        templateRepository.incrementUsageCount(templateId);

        return results;
    }

    private TemplateApplicationResult applyTemplateToClient(AgencyTemplate template, UUID clientId, User user,
                                                             Map<String, Object> customizations, Boolean overwrite,
                                                             Agency agency, String ipAddress, String userAgent) {
        try {
            AgencyClient client = clientRepository.findById(clientId)
                    .orElseThrow(() -> new ResourceNotFoundException("Client", "id", clientId));

            if (!client.getAgency().getId().equals(agency.getId())) {
                return new TemplateApplicationResult(clientId, client.getClientName(), false,
                        "Client does not belong to this agency");
            }

            // Check for existing application
            if (!Boolean.TRUE.equals(overwrite) &&
                applicationRepository.existsByTemplateIdAndClientId(template.getId(), clientId)) {
                return new TemplateApplicationResult(clientId, client.getClientName(), false,
                        "Template already applied to this client");
            }

            // Apply template (actual logic would depend on template type)
            Map<String, Object> resultSummary = executeTemplateApplication(template, client, customizations);

            // Record application
            TemplateApplication application = TemplateApplication.builder()
                    .template(template)
                    .client(client)
                    .appliedBy(user)
                    .customizations(customizations != null ? customizations : Map.of())
                    .resultSummary(resultSummary)
                    .status("applied")
                    .build();
            applicationRepository.save(application);

            // Audit log
            auditLogRepository.save(AgencyAuditLog.templateApplied(agency, client, template, user, ipAddress, userAgent));

            log.info("Template {} applied to client {} by user {}", template.getId(), clientId, user.getId());

            return new TemplateApplicationResult(clientId, client.getClientName(), true,
                    "Template applied successfully");

        } catch (Exception e) {
            log.error("Failed to apply template {} to client {}: {}", template.getId(), clientId, e.getMessage());
            return new TemplateApplicationResult(clientId, null, false, e.getMessage());
        }
    }

    private Map<String, Object> executeTemplateApplication(AgencyTemplate template, AgencyClient client,
                                                            Map<String, Object> customizations) {
        // This would contain the actual template application logic
        // For now, return a summary of what would be applied
        Map<String, Object> result = new HashMap<>();
        result.put("templateType", template.getTemplateType());
        result.put("templateName", template.getName());
        result.put("clientId", client.getId().toString());
        result.put("appliedAt", java.time.Instant.now().toString());

        // Template type specific logic would go here
        switch (template.getTemplateType()) {
            case "content_strategy" -> result.put("message", "Content strategy settings applied");
            case "website_theme" -> result.put("message", "Website theme applied");
            case "email_sequence" -> result.put("message", "Email sequences created");
            case "seo_settings" -> result.put("message", "SEO configuration applied");
            case "lead_capture" -> result.put("message", "Lead capture forms configured");
            case "report" -> result.put("message", "Report template configured");
            default -> result.put("message", "Template applied");
        }

        return result;
    }

    // Helper methods

    private Agency getAgencyByOrganization(UUID organizationId) {
        return agencyRepository.findByOrganizationIdWithOrganization(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency", "organizationId", organizationId));
    }

    private TemplateResponse mapToResponse(AgencyTemplate template) {
        TemplateResponse.CreatedByInfo createdBy = null;
        if (template.getCreatedBy() != null) {
            User user = template.getCreatedBy();
            createdBy = TemplateResponse.CreatedByInfo.builder()
                    .id(user.getId())
                    .name(user.getFirstName() + " " + user.getLastName())
                    .email(user.getEmail())
                    .build();
        }

        return TemplateResponse.builder()
                .id(template.getId())
                .agencyId(template.getAgency().getId())
                .type(template.getTemplateType())
                .name(template.getName())
                .description(template.getDescription())
                .industry(template.getIndustry())
                .templateData(template.getTemplateData())
                .isPublic(template.getIsPublic())
                .usageCount(template.getUsageCount())
                .version(template.getVersion())
                .createdBy(createdBy)
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .build();
    }

    /**
     * Result of applying a template to a client.
     */
    public record TemplateApplicationResult(UUID clientId, String clientName, boolean success, String message) {}
}
