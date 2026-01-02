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
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for bulk operations on clients.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BulkActionService {

    private final AgencyRepository agencyRepository;
    private final AgencyClientRepository clientRepository;
    private final BulkActionJobRepository jobRepository;
    private final AgencyTemplateRepository templateRepository;
    private final UserRepository userRepository;
    private final TemplateService templateService;
    private final AuditService auditService;

    /**
     * Create a bulk action job.
     */
    @Transactional
    public BulkActionResponse createBulkAction(UUID organizationId, UUID userId, BulkActionRequest request) {
        Agency agency = getAgencyByOrganization(organizationId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Validate action type
        BulkActionJob.ActionType actionType;
        try {
            actionType = BulkActionJob.ActionType.fromValue(request.getActionType());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid action type: " + request.getActionType());
        }

        // Validate client IDs belong to agency
        List<UUID> validClientIds = new ArrayList<>();
        List<AgencyClient> clients = clientRepository.findByAgencyId(agency.getId());
        Set<UUID> agencyClientIds = clients.stream()
                .map(AgencyClient::getId)
                .collect(Collectors.toSet());

        for (UUID clientId : request.getClientIds()) {
            if (agencyClientIds.contains(clientId)) {
                validClientIds.add(clientId);
            } else {
                log.warn("Client {} does not belong to agency {}", clientId, agency.getId());
            }
        }

        if (validClientIds.isEmpty()) {
            throw new ValidationException("No valid client IDs provided");
        }

        // Check for existing pending jobs of same type
        if (jobRepository.hasPendingJobOfType(agency.getId(), request.getActionType())) {
            throw new ConflictException("A bulk action of this type is already in progress");
        }

        // Validate action-specific parameters
        validateActionParameters(actionType, request.getParameters());

        // Create job
        BulkActionJob job = BulkActionJob.builder()
                .agency(agency)
                .actionType(request.getActionType())
                .clientIds(validClientIds)
                .parameters(request.getParameters() != null ? request.getParameters() : Map.of())
                .progressTotal(validClientIds.size())
                .createdBy(user)
                .build();

        job = jobRepository.save(job);

        auditService.logAsync("BulkActionJob", job.getId(), "CREATE", null,
                Map.of("actionType", request.getActionType(), "clientCount", validClientIds.size()));

        // Start async processing
        processBulkActionAsync(job.getId());

        return mapToResponse(job);
    }

    /**
     * Get bulk action job status.
     */
    @Transactional(readOnly = true)
    public BulkActionResponse getJob(UUID organizationId, UUID jobId) {
        Agency agency = getAgencyByOrganization(organizationId);

        BulkActionJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("BulkActionJob", "id", jobId));

        if (!job.getAgency().getId().equals(agency.getId())) {
            throw new ForbiddenException("Job does not belong to this agency");
        }

        return mapToResponse(job);
    }

    /**
     * List bulk action jobs.
     */
    @Transactional(readOnly = true)
    public Page<BulkActionResponse> listJobs(UUID organizationId, String actionType, Pageable pageable) {
        Agency agency = getAgencyByOrganization(organizationId);

        Page<BulkActionJob> jobs;
        if (actionType != null && !actionType.isBlank()) {
            jobs = jobRepository.findByAgencyIdAndActionTypeOrderByCreatedAtDesc(
                    agency.getId(), actionType, pageable);
        } else {
            jobs = jobRepository.findByAgencyIdOrderByCreatedAtDesc(agency.getId(), pageable);
        }

        return jobs.map(this::mapToResponse);
    }

    /**
     * Cancel a pending job.
     */
    @Transactional
    public void cancelJob(UUID organizationId, UUID jobId) {
        Agency agency = getAgencyByOrganization(organizationId);

        BulkActionJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("BulkActionJob", "id", jobId));

        if (!job.getAgency().getId().equals(agency.getId())) {
            throw new ForbiddenException("Job does not belong to this agency");
        }

        if (!job.isRunning()) {
            throw new BusinessException("JOB_NOT_RUNNING", "Job is not running and cannot be cancelled");
        }

        job.cancel();
        jobRepository.save(job);

        auditService.logAsync("BulkActionJob", jobId, "CANCEL", null, Map.of());

        log.info("Bulk action job {} cancelled", jobId);
    }

    /**
     * Process bulk action asynchronously.
     */
    @Async
    @Transactional
    public void processBulkActionAsync(UUID jobId) {
        BulkActionJob job = jobRepository.findByIdWithAgency(jobId).orElse(null);
        if (job == null || !job.isRunning()) {
            return;
        }

        job.startProcessing();
        jobRepository.save(job);

        try {
            BulkActionJob.ActionType actionType = job.getActionTypeEnum();
            List<UUID> clientIds = job.getClientIds();

            for (UUID clientId : clientIds) {
                // Check if job was cancelled
                BulkActionJob currentJob = jobRepository.findById(jobId).orElse(null);
                if (currentJob == null || !currentJob.isRunning()) {
                    break;
                }

                try {
                    executeActionForClient(job, clientId, actionType);
                    job.addResult(clientId, true, "Action completed successfully");
                } catch (Exception e) {
                    log.error("Error processing client {} for job {}: {}", clientId, jobId, e.getMessage());
                    job.addResult(clientId, false, e.getMessage());
                }

                jobRepository.save(job);
            }

            job.complete();
            jobRepository.save(job);

            log.info("Bulk action job {} completed: {} success, {} failures",
                    jobId, job.getSuccessCount(), job.getFailureCount());

        } catch (Exception e) {
            log.error("Bulk action job {} failed: {}", jobId, e.getMessage());
            job.fail(e.getMessage());
            jobRepository.save(job);
        }
    }

    private void executeActionForClient(BulkActionJob job, UUID clientId,
                                         BulkActionJob.ActionType actionType) {
        AgencyClient client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", "id", clientId));

        switch (actionType) {
            case APPLY_TEMPLATE -> {
                UUID templateId = UUID.fromString((String) job.getParameters().get("templateId"));
                Map<String, Object> customizations = (Map<String, Object>) job.getParameters().get("customizations");

                ApplyTemplateRequest request = ApplyTemplateRequest.builder()
                        .clientIds(List.of(clientId))
                        .customizations(customizations)
                        .overwriteExisting(true)
                        .build();

                templateService.applyTemplate(
                        job.getAgency().getOrganization().getId(),
                        templateId,
                        job.getCreatedBy().getId(),
                        request,
                        null, null);
            }
            case RUN_SEO_AUDIT -> {
                // Trigger SEO audit for client
                log.info("Running SEO audit for client {}", clientId);
                // This would integrate with SEO module
            }
            case GENERATE_REPORTS -> {
                // Generate reports for client
                log.info("Generating reports for client {}", clientId);
                // This would integrate with reporting module
            }
            case UPDATE_PLAN -> {
                String newPlan = (String) job.getParameters().get("plan");
                client.setPlanTier(newPlan);
                clientRepository.save(client);
            }
            case PAUSE_CLIENTS -> {
                client.pause();
                clientRepository.save(client);
            }
            case RESUME_CLIENTS -> {
                client.resume();
                clientRepository.save(client);
            }
            case SEND_NOTIFICATION -> {
                String message = (String) job.getParameters().get("message");
                log.info("Sending notification to client {}: {}", clientId, message);
                // This would integrate with notification service
            }
            case EXPORT_DATA -> {
                log.info("Exporting data for client {}", clientId);
                // This would generate export files
            }
        }
    }

    private void validateActionParameters(BulkActionJob.ActionType actionType, Map<String, Object> parameters) {
        switch (actionType) {
            case APPLY_TEMPLATE -> {
                if (parameters == null || !parameters.containsKey("templateId")) {
                    throw new ValidationException("Template ID is required for apply_template action");
                }
                try {
                    UUID.fromString((String) parameters.get("templateId"));
                } catch (Exception e) {
                    throw new ValidationException("Invalid template ID format");
                }
            }
            case UPDATE_PLAN -> {
                if (parameters == null || !parameters.containsKey("plan")) {
                    throw new ValidationException("Plan is required for update_plan action");
                }
                String plan = (String) parameters.get("plan");
                if (!List.of("starter", "professional", "enterprise").contains(plan)) {
                    throw new ValidationException("Invalid plan: " + plan);
                }
            }
            case SEND_NOTIFICATION -> {
                if (parameters == null || !parameters.containsKey("message")) {
                    throw new ValidationException("Message is required for send_notification action");
                }
            }
            // Other action types have no required parameters
        }
    }

    // Helper methods

    private Agency getAgencyByOrganization(UUID organizationId) {
        return agencyRepository.findByOrganizationIdWithOrganization(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency", "organizationId", organizationId));
    }

    private BulkActionResponse mapToResponse(BulkActionJob job) {
        List<BulkActionResponse.ResultItem> resultItems = new ArrayList<>();

        if (job.getResults() != null) {
            for (Map<String, Object> result : job.getResults()) {
                resultItems.add(BulkActionResponse.ResultItem.builder()
                        .clientId(UUID.fromString((String) result.get("clientId")))
                        .success((Boolean) result.get("success"))
                        .message((String) result.get("message"))
                        .timestamp(Instant.parse((String) result.get("timestamp")))
                        .build());
            }
        }

        return BulkActionResponse.builder()
                .id(job.getId())
                .actionType(job.getActionType())
                .status(job.getStatus())
                .progressCurrent(job.getProgressCurrent())
                .progressTotal(job.getProgressTotal())
                .progressPercentage(job.getProgressPercentage())
                .results(resultItems)
                .errorMessage(job.getErrorMessage())
                .startedAt(job.getStartedAt())
                .completedAt(job.getCompletedAt())
                .createdAt(job.getCreatedAt())
                .build();
    }
}
