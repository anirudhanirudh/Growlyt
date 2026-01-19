package com.growlyt.module.video.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.entity.*;
import com.growlyt.module.video.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Service for advanced lip-sync video generation.
 * Supports photo-to-video, video-to-video lip sync, and translation dubbing.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LipSyncService {

    private final AiVideoProviderRepository providerRepository;
    private final VideoGenerationTaskRepository taskRepository;
    private final VoiceProfileRepository voiceRepository;
    private final OrganizationRepository organizationRepository;

    /**
     * Get available lip-sync providers.
     */
    @Transactional(readOnly = true)
    public List<LipSyncProviderResponse> getAvailableProviders(UUID organizationId) {
        List<AiVideoProvider> providers = providerRepository.findEnabledByType(organizationId, "LIPSYNC");

        return providers.stream()
                .map(p -> LipSyncProviderResponse.builder()
                        .id(p.getId())
                        .name(p.getName())
                        .providerCode(p.getProviderCode())
                        .tier(p.getTier())
                        .qualityScore(p.getQualityScore())
                        .maxVideoLengthSeconds(p.getMaxVideoLengthSeconds())
                        .supportsInstantPhoto(p.getSupportsInstantPhoto())
                        .supportsEmotions(p.getSupportsEmotions())
                        .supportsGestures(p.getSupportsGestures())
                        .supports4k(p.getSupports4k())
                        .avgGenerationTimeSeconds(p.getAvgGenerationTimeSeconds())
                        .healthStatus(p.getHealthStatus())
                        .build())
                .toList();
    }

    /**
     * Start lip-sync generation from photo or video.
     */
    @Transactional
    public LipSyncJobResponse startLipSync(UUID organizationId, LipSyncRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + organizationId));

        // Validate input type
        String inputType = request.getInputType().toUpperCase();
        if (!inputType.equals("PHOTO") && !inputType.equals("VIDEO")) {
            throw new ValidationException("Input type must be PHOTO or VIDEO");
        }

        // Find appropriate provider
        AiVideoProvider provider = findBestProvider(organizationId, request.getProviderCode());

        // Create generation task
        VideoGenerationTask task = VideoGenerationTask.builder()
                .organization(organization)
                .taskType("LIPSYNC")
                .provider(provider)
                .inputUrl(request.getInputUrl())
                .status("PENDING")
                .progress(0)
                .createdAt(Instant.now())
                .build();

        // Store additional config
        Map<String, Object> config = new HashMap<>();
        config.put("inputType", inputType);
        if (request.getAudioSource() != null) {
            config.put("audioSource", request.getAudioSource());
        }
        if (request.getOptions() != null) {
            config.put("options", request.getOptions());
        }
        task.setInputConfig(config);

        VideoGenerationTask saved = taskRepository.save(task);
        log.info("Created lip-sync job {} for organization {}", saved.getId(), organizationId);

        // Start async processing
        processLipSync(saved, request);

        return LipSyncJobResponse.builder()
                .jobId(saved.getId())
                .status("PROCESSING")
                .progress(0)
                .estimatedTimeSeconds(provider.getAvgGenerationTimeSeconds())
                .provider(provider.getName())
                .startedAt(Instant.now())
                .build();
    }

    /**
     * Start video translation with lip-sync.
     */
    @Transactional
    public LipSyncJobResponse startTranslation(UUID organizationId, LipSyncTranslateRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + organizationId));

        // Find appropriate provider
        AiVideoProvider provider = findBestProvider(organizationId, request.getProviderCode());

        // Create generation task
        VideoGenerationTask task = VideoGenerationTask.builder()
                .organization(organization)
                .taskType("TRANSLATION")
                .provider(provider)
                .inputUrl(request.getInputUrl())
                .status("PENDING")
                .progress(0)
                .createdAt(Instant.now())
                .build();

        // Store translation config
        Map<String, Object> config = new HashMap<>();
        config.put("sourceLanguage", request.getSourceLanguage());
        config.put("targetLanguage", request.getTargetLanguage());
        config.put("voiceCloning", request.getVoiceCloning());
        config.put("preserveEmotion", request.getPreserveEmotion());
        task.setInputConfig(config);

        VideoGenerationTask saved = taskRepository.save(task);
        log.info("Created translation job {} for organization {}", saved.getId(), organizationId);

        // Start async processing
        processTranslation(saved, request);

        return LipSyncJobResponse.builder()
                .jobId(saved.getId())
                .status("PROCESSING")
                .progress(0)
                .estimatedTimeSeconds(provider.getAvgGenerationTimeSeconds() * 2) // Translation takes longer
                .provider(provider.getName())
                .startedAt(Instant.now())
                .build();
    }

    /**
     * Get lip-sync job status.
     */
    @Transactional(readOnly = true)
    public LipSyncJobResponse getJobStatus(UUID jobId, UUID organizationId) {
        VideoGenerationTask task = taskRepository.findById(jobId)
                .filter(t -> t.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));

        return LipSyncJobResponse.builder()
                .jobId(task.getId())
                .status(task.getStatus())
                .progress(task.getProgress())
                .outputUrl(task.getOutputUrl())
                .thumbnailUrl(task.getThumbnailUrl())
                .errorMessage(task.getErrorMessage())
                .provider(task.getProvider() != null ? task.getProvider().getName() : null)
                .startedAt(task.getCreatedAt())
                .completedAt(task.getCompletedAt())
                .build();
    }

    /**
     * Cancel a running lip-sync job.
     */
    @Transactional
    public void cancelJob(UUID jobId, UUID organizationId) {
        VideoGenerationTask task = taskRepository.findById(jobId)
                .filter(t -> t.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));

        if (task.getStatus().equals("COMPLETED") || task.getStatus().equals("FAILED")) {
            throw new ValidationException("Cannot cancel a completed or failed job");
        }

        task.setStatus("CANCELLED");
        task.setCompletedAt(Instant.now());
        taskRepository.save(task);

        log.info("Cancelled lip-sync job {} for organization {}", jobId, organizationId);
    }

    /**
     * Get recent lip-sync jobs.
     */
    @Transactional(readOnly = true)
    public List<LipSyncJobResponse> getRecentJobs(UUID organizationId, int limit) {
        List<VideoGenerationTask> tasks = taskRepository
                .findByOrganizationIdAndTaskTypeOrderByCreatedAtDesc(organizationId, "LIPSYNC")
                .stream()
                .limit(limit)
                .toList();

        return tasks.stream()
                .map(t -> LipSyncJobResponse.builder()
                        .jobId(t.getId())
                        .status(t.getStatus())
                        .progress(t.getProgress())
                        .outputUrl(t.getOutputUrl())
                        .thumbnailUrl(t.getThumbnailUrl())
                        .provider(t.getProvider() != null ? t.getProvider().getName() : null)
                        .startedAt(t.getCreatedAt())
                        .completedAt(t.getCompletedAt())
                        .build())
                .toList();
    }

    /**
     * Analyze photo for lip-sync suitability.
     */
    public PhotoAnalysisResponse analyzePhoto(UUID organizationId, String photoUrl) {
        // In production, call AI service to analyze photo
        // For now, return mock analysis

        List<String> issues = new ArrayList<>();
        boolean suitable = true;

        // Simulate analysis
        if (photoUrl == null || photoUrl.isBlank()) {
            suitable = false;
            issues.add("Photo URL is required");
        }

        // Check for common issues
        if (!photoUrl.toLowerCase().endsWith(".jpg") &&
            !photoUrl.toLowerCase().endsWith(".jpeg") &&
            !photoUrl.toLowerCase().endsWith(".png")) {
            issues.add("Recommended formats: JPG, JPEG, PNG");
        }

        PhotoAnalysisResponse.PhotoRequirements photoRequirements = PhotoAnalysisResponse.PhotoRequirements.builder()
                .minWidth(512)
                .minHeight(512)
                .maxFileSize("10MB")
                .supportedFormats(List.of("JPG", "JPEG", "PNG"))
                .requirements(List.of(
                        "Clear frontal face view",
                        "Good lighting",
                        "Neutral expression recommended",
                        "No obstructions on face"
                ))
                .build();

        return PhotoAnalysisResponse.builder()
                .suitable(suitable && issues.isEmpty())
                .faceDetected(suitable)
                .faceCount(1)
                .issues(issues)
                .qualityScore(suitable ? 85 : 0)
                .photoRequirements(photoRequirements)
                .recommendations(issues.isEmpty() ?
                        List.of("Photo looks good for lip-sync generation") :
                        issues)
                .build();
    }

    // ========== Async Processing ==========

    @Async
    protected void processLipSync(VideoGenerationTask task, LipSyncRequest request) {
        try {
            log.info("Starting lip-sync processing for job {}", task.getId());

            // Update status
            task.setStatus("PROCESSING");
            taskRepository.save(task);

            // Simulate processing steps
            updateTaskProgress(task, 10, "Analyzing input...");
            Thread.sleep(500);

            if (request.getAudioSource() != null && "TEXT".equals(request.getAudioSource().getType())) {
                updateTaskProgress(task, 30, "Generating voice...");
                Thread.sleep(1000);
            }

            updateTaskProgress(task, 50, "Generating lip movements...");
            Thread.sleep(1500);

            updateTaskProgress(task, 70, "Rendering video...");
            Thread.sleep(1000);

            updateTaskProgress(task, 90, "Finalizing...");
            Thread.sleep(500);

            // Complete
            String outputUrl = "/videos/lipsync/" + task.getId() + ".mp4";
            String thumbnailUrl = "/thumbnails/lipsync/" + task.getId() + ".jpg";

            task.setStatus("COMPLETED");
            task.setProgress(100);
            task.setOutputUrl(outputUrl);
            task.setThumbnailUrl(thumbnailUrl);
            task.setCompletedAt(Instant.now());
            taskRepository.save(task);

            log.info("Completed lip-sync processing for job {}", task.getId());
        } catch (Exception e) {
            log.error("Failed lip-sync processing for job {}: {}", task.getId(), e.getMessage());
            task.setStatus("FAILED");
            task.setErrorMessage(e.getMessage());
            task.setCompletedAt(Instant.now());
            taskRepository.save(task);
        }
    }

    @Async
    protected void processTranslation(VideoGenerationTask task, LipSyncTranslateRequest request) {
        try {
            log.info("Starting translation processing for job {}", task.getId());

            task.setStatus("PROCESSING");
            taskRepository.save(task);

            // Simulate translation steps
            updateTaskProgress(task, 10, "Extracting audio...");
            Thread.sleep(500);

            updateTaskProgress(task, 25, "Transcribing speech...");
            Thread.sleep(1000);

            updateTaskProgress(task, 40, "Translating to " + request.getTargetLanguage() + "...");
            Thread.sleep(1000);

            if (Boolean.TRUE.equals(request.getVoiceCloning())) {
                updateTaskProgress(task, 55, "Cloning voice...");
                Thread.sleep(1000);
            }

            updateTaskProgress(task, 70, "Generating translated speech...");
            Thread.sleep(1000);

            updateTaskProgress(task, 85, "Synchronizing lip movements...");
            Thread.sleep(1500);

            updateTaskProgress(task, 95, "Rendering final video...");
            Thread.sleep(500);

            // Complete
            String outputUrl = "/videos/translated/" + task.getId() + ".mp4";
            String thumbnailUrl = "/thumbnails/translated/" + task.getId() + ".jpg";

            task.setStatus("COMPLETED");
            task.setProgress(100);
            task.setOutputUrl(outputUrl);
            task.setThumbnailUrl(thumbnailUrl);
            task.setCompletedAt(Instant.now());
            taskRepository.save(task);

            log.info("Completed translation processing for job {}", task.getId());
        } catch (Exception e) {
            log.error("Failed translation processing for job {}: {}", task.getId(), e.getMessage());
            task.setStatus("FAILED");
            task.setErrorMessage(e.getMessage());
            task.setCompletedAt(Instant.now());
            taskRepository.save(task);
        }
    }

    private void updateTaskProgress(VideoGenerationTask task, int progress, String step) {
        task.setProgress(progress);
        task.setCurrentStep(step);
        taskRepository.save(task);
    }

    private AiVideoProvider findBestProvider(UUID organizationId, String preferredCode) {
        if (preferredCode != null && !preferredCode.isBlank()) {
            return providerRepository.findByCodeAndOrganization(organizationId, preferredCode)
                    .orElseGet(() -> providerRepository.findByCodeAndOrganization(null, preferredCode)
                            .orElseThrow(() -> new ValidationException("Provider not found: " + preferredCode)));
        }

        // Find best available lip-sync provider
        List<AiVideoProvider> providers = providerRepository.findEnabledByType(organizationId, "LIPSYNC");
        if (providers.isEmpty()) {
            providers = providerRepository.findEnabledByType(null, "LIPSYNC");
        }

        return providers.stream()
                .filter(p -> "HEALTHY".equals(p.getHealthStatus()) || p.getHealthStatus() == null)
                .max(Comparator.comparingInt(p -> p.getQualityScore() != null ? p.getQualityScore() : 0))
                .orElseThrow(() -> new ValidationException("No lip-sync providers available"));
    }

    // ========== Response DTOs ==========

    @lombok.Data
    @lombok.Builder
    public static class LipSyncProviderResponse {
        private UUID id;
        private String name;
        private String providerCode;
        private String tier;
        private Integer qualityScore;
        private Integer maxVideoLengthSeconds;
        private Boolean supportsInstantPhoto;
        private Boolean supportsEmotions;
        private Boolean supportsGestures;
        private Boolean supports4k;
        private Integer avgGenerationTimeSeconds;
        private String healthStatus;
    }

    @lombok.Data
    @lombok.Builder
    public static class LipSyncJobResponse {
        private UUID jobId;
        private String status;
        private Integer progress;
        private String outputUrl;
        private String thumbnailUrl;
        private String errorMessage;
        private Integer estimatedTimeSeconds;
        private String provider;
        private Instant startedAt;
        private Instant completedAt;
    }
}
