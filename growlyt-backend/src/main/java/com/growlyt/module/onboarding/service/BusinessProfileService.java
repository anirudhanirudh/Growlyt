package com.growlyt.module.onboarding.service;

import com.growlyt.module.onboarding.dto.*;
import com.growlyt.module.onboarding.entity.*;
import com.growlyt.module.onboarding.mapper.BusinessProfileMapper;
import com.growlyt.module.onboarding.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Service for managing business profiles.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BusinessProfileService {

    private final BusinessProfileRepository profileRepository;
    private final IndustryRepository industryRepository;
    private final OrganizationRepository organizationRepository;
    private final AiGenerationTaskRepository taskRepository;
    private final BusinessProfileMapper profileMapper;
    private final AiBusinessProfilerService aiProfilerService;

    /**
     * Get the active business profile for an organization.
     * Auto-creates a basic profile if none exists.
     */
    @Transactional
    public BusinessProfileResponse getProfile(UUID organizationId) {
        BusinessProfile profile = profileRepository.findActiveByOrganizationIdWithRelationships(organizationId)
                .or(() -> profileRepository.findLatestByOrganizationId(organizationId))
                .orElseGet(() -> createDefaultProfile(organizationId));

        return profileMapper.toResponse(profile);
    }

    /**
     * Create a default business profile for an organization.
     */
    private BusinessProfile createDefaultProfile(UUID organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        BusinessProfile profile = BusinessProfile.builder()
                .organization(organization)
                .businessName(organization.getName())
                .status(ProfileStatus.DRAFT)
                .sourceType(ProfileSourceType.MANUAL)
                .onboardingCompleted(false)
                .onboardingStep(1)
                .build();

        profile = profileRepository.save(profile);
        log.info("Auto-created business profile {} for organization {}", profile.getId(), organizationId);
        return profile;
    }

    /**
     * Get a business profile by ID.
     */
    @Transactional(readOnly = true)
    public BusinessProfileResponse getProfileById(UUID profileId, UUID organizationId) {
        BusinessProfile profile = profileRepository.findByIdWithRelationships(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Business profile not found"));

        // Verify ownership
        if (!profile.getOrganizationId().equals(organizationId)) {
            throw new ResourceNotFoundException("Business profile not found");
        }

        return profileMapper.toResponse(profile);
    }

    /**
     * Create a new business profile.
     */
    @Transactional
    public BusinessProfileResponse createProfile(CreateBusinessProfileRequest request, UUID organizationId) {
        // Check if active profile already exists
        if (profileRepository.existsActiveByOrganizationId(organizationId)) {
            throw new ConflictException("An active business profile already exists for this organization");
        }

        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        BusinessProfile profile = profileMapper.toEntity(request);
        profile.setOrganization(organization);
        profile.setStatus(ProfileStatus.DRAFT);
        profile.setSourceType(ProfileSourceType.MANUAL);

        // Set industry if provided
        if (request.getIndustryId() != null) {
            Industry industry = industryRepository.findById(request.getIndustryId())
                    .orElseThrow(() -> new ValidationException("Industry not found"));
            profile.setIndustry(industry);
        }

        profile = profileRepository.save(profile);
        log.info("Created business profile {} for organization {}", profile.getId(), organizationId);

        return profileMapper.toResponse(profile);
    }

    /**
     * Update an existing business profile.
     */
    @Transactional
    public BusinessProfileResponse updateProfile(UpdateBusinessProfileRequest request, UUID organizationId) {
        BusinessProfile profile = profileRepository.findActiveByOrganizationId(organizationId)
                .or(() -> profileRepository.findLatestByOrganizationId(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Business profile not found"));

        profileMapper.updateEntity(request, profile);

        // Update industry if provided
        if (request.getIndustryId() != null) {
            Industry industry = industryRepository.findById(request.getIndustryId())
                    .orElseThrow(() -> new ValidationException("Industry not found"));
            profile.setIndustry(industry);
        }

        // Update goals if provided
        if (request.getTargetMonthlyTraffic() != null) {
            profile.setTargetMonthlyTraffic(request.getTargetMonthlyTraffic());
        }
        if (request.getTargetMonthlyLeads() != null) {
            profile.setTargetMonthlyLeads(request.getTargetMonthlyLeads());
        }
        if (request.getTargetMonthlyRevenue() != null) {
            profile.setTargetMonthlyRevenue(request.getTargetMonthlyRevenue());
        }

        profile = profileRepository.save(profile);
        log.info("Updated business profile {} for organization {}", profile.getId(), organizationId);

        return profileMapper.toResponse(profile);
    }

    /**
     * Activate a draft profile.
     */
    @Transactional
    public BusinessProfileResponse activateProfile(UUID organizationId) {
        BusinessProfile profile = profileRepository.findLatestByOrganizationId(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Business profile not found"));

        if (!profile.isComplete()) {
            throw new ValidationException("Profile is not complete. Please fill in all required fields.");
        }

        // Archive any existing active profile
        profileRepository.findActiveByOrganizationId(organizationId)
                .ifPresent(existing -> {
                    existing.archive();
                    profileRepository.save(existing);
                });

        profile.activate();
        profile = profileRepository.save(profile);
        log.info("Activated business profile {} for organization {}", profile.getId(), organizationId);

        return profileMapper.toResponse(profile);
    }

    /**
     * Start AI profile generation.
     */
    @Transactional
    public GenerationTaskResponse generateProfile(GenerateProfileRequest request, UUID organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        // Create the generation task
        Map<String, Object> taskInput = new HashMap<>();
        taskInput.put("inputType", request.getInputType().name());
        taskInput.put("input", request.getInput());
        taskInput.put("generatePersonas", request.isGeneratePersonas());
        taskInput.put("personaCount", request.getPersonaCount());
        taskInput.put("generateCompetitors", request.isGenerateCompetitors());
        taskInput.put("competitorCount", request.getCompetitorCount());
        taskInput.put("generateBrandVoice", request.isGenerateBrandVoice());

        AiGenerationTask task = AiGenerationTask.builder()
                .organization(organization)
                .taskType(AiGenerationTask.TYPE_PROFILE)
                .taskInput(taskInput)
                .status(AiGenerationTask.STATUS_PENDING)
                .estimatedDurationSeconds(getEstimatedDuration(request.getInputType()))
                .build();

        task = taskRepository.save(task);
        log.info("Created AI generation task {} for organization {}", task.getId(), organizationId);

        // Start the async processing
        UUID finalTaskId = task.getId();
        aiProfilerService.startTask(finalTaskId);

        return GenerationTaskResponse.builder()
                .taskId(task.getId())
                .status(task.getStatus())
                .progress(0)
                .estimatedTimeSeconds(task.getEstimatedDurationSeconds())
                .message("Analyzing your business...")
                .build();
    }

    /**
     * Get generation task status.
     */
    @Transactional(readOnly = true)
    public GenerationTaskResponse getGenerationTaskStatus(UUID taskId, UUID organizationId) {
        AiGenerationTask task = taskRepository.findByIdAndOrganizationId(taskId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Generation task not found"));

        GenerationTaskResponse.GenerationTaskResponseBuilder responseBuilder = GenerationTaskResponse.builder()
                .taskId(task.getId())
                .status(task.getStatus())
                .progress(task.getProgress())
                .estimatedTimeSeconds(task.getEstimatedRemainingSeconds())
                .startedAt(task.getStartedAt())
                .completedAt(task.getCompletedAt());

        if (task.isCompleted()) {
            responseBuilder.message("Generation complete!");
            if (task.getResult() != null) {
                responseBuilder.result(task.getResult());
                // If result contains a profile ID, fetch and include the profile
                Object profileIdObj = task.getResult().get("profileId");
                if (profileIdObj != null) {
                    try {
                        UUID profileId = UUID.fromString(profileIdObj.toString());
                        profileRepository.findByIdWithRelationships(profileId)
                                .ifPresent(profile -> responseBuilder.businessProfile(profileMapper.toResponse(profile)));
                    } catch (Exception e) {
                        log.warn("Failed to load profile from task result", e);
                    }
                }
            }
        } else if (task.isFailed()) {
            responseBuilder.message("Generation failed");
            responseBuilder.errorMessage(task.getErrorMessage());
        } else if (task.isProcessing()) {
            responseBuilder.message(getProgressMessage(task.getProgress()));
        } else {
            responseBuilder.message("Waiting to start...");
        }

        return responseBuilder.build();
    }

    /**
     * Delete a business profile.
     */
    @Transactional
    public void deleteProfile(UUID organizationId) {
        BusinessProfile profile = profileRepository.findActiveByOrganizationId(organizationId)
                .or(() -> profileRepository.findLatestByOrganizationId(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Business profile not found"));

        profileRepository.delete(profile);
        log.info("Deleted business profile {} for organization {}", profile.getId(), organizationId);
    }

    /**
     * Check if organization has completed onboarding.
     */
    @Transactional(readOnly = true)
    public boolean hasCompletedOnboarding(UUID organizationId) {
        return profileRepository.findActiveByOrganizationId(organizationId)
                .map(profile -> profile.getOnboardingCompleted() != null && profile.getOnboardingCompleted())
                .orElse(false);
    }

    // Helper methods

    private int getEstimatedDuration(GenerateProfileRequest.InputType inputType) {
        return switch (inputType) {
            case DESCRIPTION -> 30;
            case URL -> 60;
            case DOCUMENT -> 45;
        };
    }

    private String getProgressMessage(Integer progress) {
        if (progress == null || progress < 20) {
            return "Starting analysis...";
        } else if (progress < 40) {
            return "Extracting business information...";
        } else if (progress < 60) {
            return "Analyzing value proposition...";
        } else if (progress < 80) {
            return "Generating target personas...";
        } else {
            return "Finalizing profile...";
        }
    }
}
