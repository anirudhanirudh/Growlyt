package com.growlyt.module.video.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.video.dto.VideoGenerationStatusResponse;
import com.growlyt.module.video.entity.*;
import com.growlyt.module.video.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoGenerationService {

    private final VideoProjectRepository projectRepository;
    private final VideoSceneRepository sceneRepository;
    private final VideoGenerationTaskRepository taskRepository;
    private final AiVideoProviderRepository providerRepository;
    private final OrganizationRepository organizationRepository;

    @Transactional
    public VideoGenerationStatusResponse startGeneration(UUID projectId, UUID organizationId) {
        VideoProject project = projectRepository.findById(projectId)
                .filter(p -> p.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Video project not found: " + projectId));

        if (!project.canGenerate()) {
            throw new ValidationException("Cannot generate video in status: " + project.getStatus());
        }

        if (project.getScript() == null || project.getScript().isBlank()) {
            throw new ValidationException("Script is required before generation");
        }

        // Select provider
        AiVideoProvider provider = selectProvider(organizationId, "AVATAR");
        project.setProvider(provider);
        project.setProviderCode(provider.getProviderCode());

        // Create generation task
        VideoGenerationTask task = VideoGenerationTask.builder()
                .organization(project.getOrganization())
                .taskType(VideoGenerationTask.TaskType.FULL_VIDEO.name())
                .entityId(projectId)
                .entityType("VIDEO_PROJECT")
                .provider(provider)
                .providerCode(provider.getProviderCode())
                .status(VideoGenerationTask.TaskStatus.PENDING.name())
                .progress(0)
                .currentStep("Initializing")
                .inputData(buildInputData(project))
                .creditsEstimated(estimateCredits(project))
                .estimatedCostUsd(estimateCost(project, provider))
                .build();

        task.queue();
        task = taskRepository.save(task);

        // Start project generation
        project.startGeneration();
        projectRepository.save(project);

        // Trigger async generation
        triggerGeneration(task.getId());

        log.info("Started video generation for project {} using provider {}", projectId, provider.getProviderCode());

        return buildStatusResponse(project, task);
    }

    @Transactional(readOnly = true)
    public VideoGenerationStatusResponse getGenerationStatus(UUID projectId, UUID organizationId) {
        VideoProject project = projectRepository.findById(projectId)
                .filter(p -> p.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Video project not found: " + projectId));

        // Get latest task
        List<VideoGenerationTask> tasks = taskRepository.findLatestByEntity(
                projectId, "VIDEO_PROJECT", PageRequest.of(0, 1));

        VideoGenerationTask task = tasks.isEmpty() ? null : tasks.get(0);

        return buildStatusResponse(project, task);
    }

    @Transactional
    public void cancelGeneration(UUID projectId, UUID organizationId) {
        VideoProject project = projectRepository.findById(projectId)
                .filter(p -> p.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Video project not found: " + projectId));

        if (!"GENERATING".equals(project.getStatus())) {
            throw new ValidationException("Cannot cancel project not in GENERATING status");
        }

        // Cancel any active tasks
        List<VideoGenerationTask> activeTasks = taskRepository.findActiveByOrganizationId(organizationId);
        for (VideoGenerationTask task : activeTasks) {
            if (task.getEntityId().equals(projectId)) {
                task.cancel();
                taskRepository.save(task);
            }
        }

        // Reset project status
        project.setStatus(VideoStatus.DRAFT.name());
        project.setProgress(0);
        project.setCurrentStep(null);
        projectRepository.save(project);

        log.info("Cancelled generation for project {}", projectId);
    }

    @Async
    public CompletableFuture<Void> triggerGeneration(UUID taskId) {
        return CompletableFuture.runAsync(() -> {
            try {
                processGeneration(taskId);
            } catch (Exception e) {
                log.error("Error processing generation task {}", taskId, e);
                handleGenerationError(taskId, e.getMessage());
            }
        });
    }

    @Transactional
    public void processGeneration(UUID taskId) {
        VideoGenerationTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));

        task.start();
        taskRepository.save(task);

        VideoProject project = projectRepository.findById(task.getEntityId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + task.getEntityId()));

        try {
            // Simulate generation stages
            updateProgress(task, project, 10, "Analyzing script");
            simulateDelay(2000);

            updateProgress(task, project, 25, "Generating voice audio");
            simulateDelay(3000);

            updateProgress(task, project, 50, "Rendering avatar video");
            simulateDelay(5000);

            updateProgress(task, project, 75, "Applying effects");
            simulateDelay(2000);

            updateProgress(task, project, 90, "Final encoding");
            simulateDelay(2000);

            // Complete generation
            String outputUrl = "https://cdn.growlyt.com/videos/" + project.getId() + "/output.mp4";
            int durationSeconds = estimateDuration(project.getScript());

            task.complete(outputUrl, Map.of(
                    "duration", durationSeconds,
                    "resolution", project.getQuality(),
                    "format", "mp4"
            ));
            taskRepository.save(task);

            project.completeGeneration(outputUrl, durationSeconds);
            project.setOutputThumbnailUrl("https://cdn.growlyt.com/videos/" + project.getId() + "/thumb.jpg");
            project.setOutputResolution(project.getQualityEnum().getResolution());
            project.setLipSyncScore(95);
            project.setRealismScore(92);
            project.setOverallQualityScore(94);
            projectRepository.save(project);

            log.info("Completed video generation for project {}", project.getId());

        } catch (Exception e) {
            handleGenerationError(taskId, e.getMessage());
            throw e;
        }
    }

    private void handleGenerationError(UUID taskId, String errorMessage) {
        taskRepository.findById(taskId).ifPresent(task -> {
            task.fail(errorMessage, "GENERATION_FAILED");
            taskRepository.save(task);

            projectRepository.findById(task.getEntityId()).ifPresent(project -> {
                project.failGeneration(errorMessage);
                projectRepository.save(project);
            });
        });
    }

    private void updateProgress(VideoGenerationTask task, VideoProject project, int progress, String step) {
        task.updateProgress(progress, step);
        taskRepository.save(task);

        project.setProgress(progress);
        project.setCurrentStep(step);
        projectRepository.save(project);
    }

    private void simulateDelay(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private AiVideoProvider selectProvider(UUID organizationId, String providerType) {
        List<AiVideoProvider> providers = providerRepository.findBestAvailableByType(organizationId, providerType);

        if (providers.isEmpty()) {
            throw new ValidationException("No available " + providerType + " providers");
        }

        // Return first available provider (sorted by priority)
        return providers.get(0);
    }

    private Map<String, Object> buildInputData(VideoProject project) {
        Map<String, Object> data = new HashMap<>();
        data.put("projectId", project.getId().toString());
        data.put("script", project.getScript());
        data.put("quality", project.getQuality());
        data.put("videoType", project.getVideoType());
        data.put("videoFormat", project.getVideoFormat());

        if (project.getAvatar() != null) {
            data.put("avatarId", project.getAvatar().getId().toString());
        }
        if (project.getVoice() != null) {
            data.put("voiceId", project.getVoice().getId().toString());
        }

        return data;
    }

    private int estimateCredits(VideoProject project) {
        // Estimate based on script length
        int wordCount = project.getScript() != null ? project.getScript().split("\\s+").length : 0;
        int estimatedSeconds = wordCount * 60 / 150; // ~150 words per minute
        return Math.max(1, estimatedSeconds / 60); // 1 credit per minute
    }

    private BigDecimal estimateCost(VideoProject project, AiVideoProvider provider) {
        if (provider.getCostPerMinute() == null) {
            return BigDecimal.ZERO;
        }

        int credits = estimateCredits(project);
        return provider.getCostPerMinute().multiply(BigDecimal.valueOf(credits));
    }

    private int estimateDuration(String script) {
        if (script == null) return 60;
        int wordCount = script.split("\\s+").length;
        return Math.max(30, wordCount * 60 / 150); // ~150 words per minute
    }

    private VideoGenerationStatusResponse buildStatusResponse(VideoProject project, VideoGenerationTask task) {
        List<VideoGenerationStatusResponse.GenerationStage> stages = Arrays.asList(
                VideoGenerationStatusResponse.GenerationStage.builder()
                        .name("Script analysis")
                        .status(getStageStatus(project.getProgress(), 10))
                        .progress(getStageProgress(project.getProgress(), 0, 10))
                        .build(),
                VideoGenerationStatusResponse.GenerationStage.builder()
                        .name("Voice synthesis")
                        .status(getStageStatus(project.getProgress(), 25))
                        .progress(getStageProgress(project.getProgress(), 10, 25))
                        .build(),
                VideoGenerationStatusResponse.GenerationStage.builder()
                        .name("Avatar rendering")
                        .status(getStageStatus(project.getProgress(), 75))
                        .progress(getStageProgress(project.getProgress(), 25, 75))
                        .build(),
                VideoGenerationStatusResponse.GenerationStage.builder()
                        .name("Final encoding")
                        .status(getStageStatus(project.getProgress(), 100))
                        .progress(getStageProgress(project.getProgress(), 75, 100))
                        .build()
        );

        return VideoGenerationStatusResponse.builder()
                .projectId(project.getId())
                .taskId(task != null ? task.getId() : null)
                .status(project.getStatus())
                .progress(project.getProgress())
                .currentStep(project.getCurrentStep())
                .stages(stages)
                .providerCode(project.getProviderCode())
                .providerTaskId(task != null ? task.getProviderTaskId() : null)
                .outputUrl(project.getOutputUrl())
                .outputDurationSeconds(project.getOutputDurationSeconds())
                .lipSyncScore(project.getLipSyncScore())
                .realismScore(project.getRealismScore())
                .overallQualityScore(project.getOverallQualityScore())
                .cost(project.getGenerationCostUsd())
                .creditsUsed(project.getCreditsUsed())
                .errorMessage(project.getErrorMessage())
                .startedAt(project.getGenerationStartedAt())
                .completedAt(project.getGenerationCompletedAt())
                .processingTimeSeconds(project.getProcessingTimeSeconds())
                .build();
    }

    private String getStageStatus(Integer progress, int threshold) {
        if (progress == null) return "PENDING";
        if (progress >= threshold) return "COMPLETED";
        if (progress >= threshold - 25) return "IN_PROGRESS";
        return "PENDING";
    }

    private int getStageProgress(Integer progress, int start, int end) {
        if (progress == null) return 0;
        if (progress >= end) return 100;
        if (progress <= start) return 0;
        return (int) ((progress - start) * 100.0 / (end - start));
    }
}
