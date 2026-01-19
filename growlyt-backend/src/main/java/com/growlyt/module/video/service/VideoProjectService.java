package com.growlyt.module.video.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.content.entity.Article;
import com.growlyt.module.content.repository.ArticleRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.entity.*;
import com.growlyt.module.video.mapper.VideoProjectMapper;
import com.growlyt.module.video.mapper.VideoSceneMapper;
import com.growlyt.module.video.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoProjectService {

    private final VideoProjectRepository projectRepository;
    private final VideoSceneRepository sceneRepository;
    private final VideoProjectMapper projectMapper;
    private final VideoSceneMapper sceneMapper;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;
    private final AvatarRepository avatarRepository;
    private final VoiceProfileRepository voiceProfileRepository;
    private final VideoTemplateRepository templateRepository;
    private final AiVideoProviderRepository providerRepository;

    @Transactional(readOnly = true)
    public Page<VideoProjectResponse> getProjects(UUID organizationId, String status, String videoType, String search, Pageable pageable) {
        Page<VideoProject> projects = projectRepository.findWithFilters(organizationId, status, videoType, search, pageable);
        return projects.map(projectMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<VideoProjectResponse> getRecentProjects(UUID organizationId, int limit) {
        List<VideoProject> projects = projectRepository.findRecentByOrganizationId(organizationId, PageRequest.of(0, limit));
        return projectMapper.toResponseList(projects);
    }

    @Transactional(readOnly = true)
    public VideoProjectResponse getProject(UUID id, UUID organizationId) {
        VideoProject project = projectRepository.findById(id)
                .filter(p -> p.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Video project not found: " + id));
        return projectMapper.toResponse(project);
    }

    @Transactional
    public VideoProjectResponse createProject(UUID organizationId, UUID userId, CreateVideoProjectRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + organizationId));

        User user = userId != null ? userRepository.findById(userId).orElse(null) : null;

        VideoProject project = projectMapper.toEntity(request);
        project.setOrganization(organization);
        project.setCreatedBy(user);

        // Set references
        if (request.getSourceArticleId() != null) {
            Article article = articleRepository.findById(request.getSourceArticleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Article not found: " + request.getSourceArticleId()));
            project.setSourceArticle(article);
            project.setSourceType("ARTICLE");
        }

        if (request.getAvatarId() != null) {
            avatarRepository.findByIdForOrganization(request.getAvatarId(), organizationId)
                    .ifPresent(project::setAvatar);
        }

        if (request.getVoiceId() != null) {
            voiceProfileRepository.findByIdForOrganization(request.getVoiceId(), organizationId)
                    .ifPresent(project::setVoice);
        }

        if (request.getTemplateId() != null) {
            templateRepository.findByIdForOrganization(request.getTemplateId(), organizationId)
                    .ifPresent(project::setTemplate);
        }

        if (request.getProviderCode() != null) {
            providerRepository.findByCodeAndOrganization(organizationId, request.getProviderCode())
                    .ifPresent(project::setProvider);
        }

        // Set defaults
        if (project.getLanguage() == null) {
            project.setLanguage("en-US");
        }
        if (project.getQuality() == null) {
            project.setQuality("HIGH");
        }

        VideoProject saved = projectRepository.save(project);
        log.info("Created video project {} for organization {}", saved.getId(), organizationId);

        return projectMapper.toResponse(saved);
    }

    @Transactional
    public VideoProjectResponse createFromArticle(UUID organizationId, UUID userId, CreateFromArticleRequest request) {
        Article article = articleRepository.findById(request.getArticleId())
                .orElseThrow(() -> new ResourceNotFoundException("Article not found: " + request.getArticleId()));

        // Generate script from article content
        String script = generateScriptFromArticle(article);

        CreateVideoProjectRequest projectRequest = new CreateVideoProjectRequest();
        projectRequest.setTitle(article.getTitle());
        projectRequest.setDescription("Video created from article: " + article.getTitle());
        projectRequest.setSourceArticleId(article.getId());
        projectRequest.setSourceType("ARTICLE");
        projectRequest.setSourceContent(article.getContent());
        projectRequest.setVideoType(request.getVideoType() != null ? request.getVideoType() : "FULL_VIDEO");
        projectRequest.setVideoFormat(request.getVideoFormat() != null ? request.getVideoFormat() : "LANDSCAPE");
        projectRequest.setTargetDurationSeconds(request.getTargetDurationSeconds());
        projectRequest.setAvatarId(request.getAvatarId());
        projectRequest.setVoiceId(request.getVoiceId());
        projectRequest.setTemplateId(request.getTemplateId());
        projectRequest.setStyleConfig(request.getStyleConfig());
        projectRequest.setQuality(request.getQuality());
        projectRequest.setGenerateCaptions(request.getGenerateCaptions());
        projectRequest.setIncludeBackgroundMusic(request.getIncludeBackgroundMusic());
        projectRequest.setProviderCode(request.getProviderCode());
        projectRequest.setScript(script);

        // Generate script sections
        List<Map<String, Object>> scriptSections = generateScriptSections(article, script);
        projectRequest.setScriptSections(scriptSections);

        return createProject(organizationId, userId, projectRequest);
    }

    @Transactional
    public VideoProjectResponse updateProject(UUID id, UUID organizationId, CreateVideoProjectRequest request) {
        VideoProject project = projectRepository.findById(id)
                .filter(p -> p.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Video project not found: " + id));

        if (!project.canEdit()) {
            throw new ValidationException("Cannot edit project in status: " + project.getStatus());
        }

        if (request.getTitle() != null) {
            project.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        if (request.getScript() != null) {
            project.setScript(request.getScript());
        }
        if (request.getScriptSections() != null) {
            project.setScriptSections(request.getScriptSections());
        }
        if (request.getStyleConfig() != null) {
            project.setStyleConfig(request.getStyleConfig());
        }
        if (request.getBrandConfig() != null) {
            project.setBrandConfig(request.getBrandConfig());
        }
        if (request.getQuality() != null) {
            project.setQuality(request.getQuality());
        }
        if (request.getGenerateCaptions() != null) {
            project.setGenerateCaptions(request.getGenerateCaptions());
        }
        if (request.getIncludeBackgroundMusic() != null) {
            project.setIncludeBackgroundMusic(request.getIncludeBackgroundMusic());
        }
        if (request.getBackgroundMusicVolume() != null) {
            project.setBackgroundMusicVolume(request.getBackgroundMusicVolume());
        }

        // Update references
        if (request.getAvatarId() != null) {
            avatarRepository.findByIdForOrganization(request.getAvatarId(), organizationId)
                    .ifPresent(project::setAvatar);
        }
        if (request.getVoiceId() != null) {
            voiceProfileRepository.findByIdForOrganization(request.getVoiceId(), organizationId)
                    .ifPresent(project::setVoice);
        }
        if (request.getTemplateId() != null) {
            templateRepository.findByIdForOrganization(request.getTemplateId(), organizationId)
                    .ifPresent(project::setTemplate);
        }

        VideoProject saved = projectRepository.save(project);
        return projectMapper.toResponse(saved);
    }

    @Transactional
    public void deleteProject(UUID id, UUID organizationId) {
        VideoProject project = projectRepository.findById(id)
                .filter(p -> p.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Video project not found: " + id));

        projectRepository.delete(project);
        log.info("Deleted video project {} for organization {}", id, organizationId);
    }

    // Scene Management

    @Transactional(readOnly = true)
    public List<VideoSceneResponse> getScenes(UUID projectId, UUID organizationId) {
        // Verify access
        projectRepository.findById(projectId)
                .filter(p -> p.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Video project not found: " + projectId));

        List<VideoScene> scenes = sceneRepository.findByProjectIdOrderBySceneNumberAsc(projectId);
        return sceneMapper.toResponseList(scenes);
    }

    @Transactional
    public VideoSceneResponse addScene(UUID projectId, UUID organizationId, CreateVideoSceneRequest request) {
        VideoProject project = projectRepository.findById(projectId)
                .filter(p -> p.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Video project not found: " + projectId));

        if (!project.canEdit()) {
            throw new ValidationException("Cannot edit project in status: " + project.getStatus());
        }

        VideoScene scene = sceneMapper.toEntity(request);
        scene.setProject(project);

        // Set scene number
        if (request.getSceneNumber() == null) {
            int maxNumber = sceneRepository.getMaxSceneNumber(projectId);
            scene.setSceneNumber(maxNumber + 1);
        }

        // Set avatar if specified
        if (request.getAvatarId() != null) {
            avatarRepository.findByIdForOrganization(request.getAvatarId(), organizationId)
                    .ifPresent(scene::setAvatar);
        } else if (project.getAvatar() != null) {
            scene.setAvatar(project.getAvatar());
        }

        // Set voice if specified
        if (request.getVoiceId() != null) {
            voiceProfileRepository.findByIdForOrganization(request.getVoiceId(), organizationId)
                    .ifPresent(scene::setVoice);
        } else if (project.getVoice() != null) {
            scene.setVoice(project.getVoice());
        }

        VideoScene saved = sceneRepository.save(scene);
        return sceneMapper.toResponse(saved);
    }

    @Transactional
    public VideoSceneResponse updateScene(UUID sceneId, UUID organizationId, CreateVideoSceneRequest request) {
        VideoScene scene = sceneRepository.findById(sceneId)
                .orElseThrow(() -> new ResourceNotFoundException("Scene not found: " + sceneId));

        // Verify access
        if (!scene.getProject().getOrganization().getId().equals(organizationId)) {
            throw new ResourceNotFoundException("Scene not found: " + sceneId);
        }

        if (!scene.getProject().canEdit()) {
            throw new ValidationException("Cannot edit project in status: " + scene.getProject().getStatus());
        }

        if (request.getScriptText() != null) {
            scene.setScriptText(request.getScriptText());
        }
        if (request.getDurationSeconds() != null) {
            scene.setDurationSeconds(request.getDurationSeconds());
        }
        if (request.getBackgroundType() != null) {
            scene.setBackgroundType(request.getBackgroundType());
        }
        if (request.getBackgroundAssetUrl() != null) {
            scene.setBackgroundAssetUrl(request.getBackgroundAssetUrl());
        }
        if (request.getBackgroundConfig() != null) {
            scene.setBackgroundConfig(request.getBackgroundConfig());
        }
        if (request.getTextOverlays() != null) {
            scene.setTextOverlays(request.getTextOverlays());
        }
        if (request.getMediaAssets() != null) {
            scene.setMediaAssets(request.getMediaAssets());
        }
        if (request.getTransitionIn() != null) {
            scene.setTransitionIn(request.getTransitionIn());
        }
        if (request.getTransitionOut() != null) {
            scene.setTransitionOut(request.getTransitionOut());
        }

        // Mark as needing regeneration
        scene.setIsGenerated(false);

        VideoScene saved = sceneRepository.save(scene);
        return sceneMapper.toResponse(saved);
    }

    @Transactional
    public void deleteScene(UUID sceneId, UUID organizationId) {
        VideoScene scene = sceneRepository.findById(sceneId)
                .orElseThrow(() -> new ResourceNotFoundException("Scene not found: " + sceneId));

        // Verify access
        if (!scene.getProject().getOrganization().getId().equals(organizationId)) {
            throw new ResourceNotFoundException("Scene not found: " + sceneId);
        }

        if (!scene.getProject().canEdit()) {
            throw new ValidationException("Cannot edit project in status: " + scene.getProject().getStatus());
        }

        int deletedNumber = scene.getSceneNumber();
        UUID projectId = scene.getProject().getId();

        sceneRepository.delete(scene);
        sceneRepository.decrementSceneNumbersAfter(projectId, deletedNumber);
    }

    // Stats

    @Transactional(readOnly = true)
    public VideoStatsResponse getStats(UUID organizationId) {
        Object[] stats = projectRepository.getStatsForOrganization(organizationId);
        List<Object[]> statusCounts = projectRepository.countByStatusForOrganization(organizationId);

        Map<String, Long> byStatus = new HashMap<>();
        long generating = 0;
        for (Object[] row : statusCounts) {
            String status = (String) row[0];
            Long count = (Long) row[1];
            byStatus.put(status, count);
            if ("GENERATING".equals(status)) {
                generating = count;
            }
        }

        Long totalProjects = stats[0] != null ? (Long) stats[0] : 0L;
        Long readyProjects = stats[1] != null ? (Long) stats[1] : 0L;
        Long publishedProjects = stats[2] != null ? (Long) stats[2] : 0L;
        Long totalDurationSeconds = stats[3] != null ? ((Number) stats[3]).longValue() : 0L;

        return VideoStatsResponse.builder()
                .totalProjects(totalProjects)
                .draftProjects(byStatus.getOrDefault("DRAFT", 0L))
                .readyProjects(readyProjects)
                .publishedProjects(publishedProjects)
                .generatingProjects(generating)
                .totalDurationSeconds(totalDurationSeconds)
                .totalDurationHours(totalDurationSeconds / 3600.0)
                .projectsByStatus(byStatus)
                .build();
    }

    // Helper methods

    private String generateScriptFromArticle(Article article) {
        // Simple script generation from article content
        // In production, this would use an LLM

        StringBuilder script = new StringBuilder();

        // Intro
        script.append("Welcome! Today we're going to talk about ");
        script.append(article.getTitle().toLowerCase());
        script.append(".\n\n");

        // Main content - simplified
        String content = article.getContent();
        if (content != null) {
            // Strip HTML tags and truncate
            String plainText = content.replaceAll("<[^>]*>", " ")
                    .replaceAll("\\s+", " ")
                    .trim();

            // Limit to ~500 words
            String[] words = plainText.split("\\s+");
            int wordLimit = Math.min(words.length, 500);
            script.append(String.join(" ", Arrays.copyOf(words, wordLimit)));
            script.append("\n\n");
        }

        // Outro
        script.append("Thanks for watching! If you found this helpful, don't forget to like and subscribe.");

        return script.toString();
    }

    private List<Map<String, Object>> generateScriptSections(Article article, String script) {
        List<Map<String, Object>> sections = new ArrayList<>();

        // Intro section
        Map<String, Object> intro = new HashMap<>();
        intro.put("type", "INTRO");
        intro.put("title", "Introduction");
        intro.put("text", "Welcome! Today we're going to talk about " + article.getTitle().toLowerCase() + ".");
        intro.put("durationSeconds", 15);
        sections.add(intro);

        // Content sections - in production, would analyze article structure
        Map<String, Object> content = new HashMap<>();
        content.put("type", "CONTENT");
        content.put("title", "Main Content");
        content.put("text", script.substring(Math.min(script.length(), script.indexOf('\n') + 1)));
        content.put("durationSeconds", 120);
        sections.add(content);

        // CTA section
        Map<String, Object> cta = new HashMap<>();
        cta.put("type", "CTA");
        cta.put("title", "Call to Action");
        cta.put("text", "Thanks for watching! If you found this helpful, don't forget to like and subscribe.");
        cta.put("durationSeconds", 10);
        sections.add(cta);

        return sections;
    }
}
