package com.growlyt.module.video.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.entity.*;
import com.growlyt.module.video.mapper.PublishedVideoMapper;
import com.growlyt.module.video.mapper.VideoPlatformConnectionMapper;
import com.growlyt.module.video.repository.*;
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

/**
 * Service for publishing videos to social platforms.
 * Handles YouTube, TikTok, Instagram, LinkedIn integrations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VideoPublishingService {

    private final PublishedVideoRepository publishedVideoRepository;
    private final VideoPlatformConnectionRepository connectionRepository;
    private final VideoProjectRepository projectRepository;
    private final PublishedVideoMapper publishedVideoMapper;
    private final VideoPlatformConnectionMapper connectionMapper;
    private final OrganizationRepository organizationRepository;

    // ========== Platform Connections ==========

    @Transactional(readOnly = true)
    public List<VideoPlatformConnectionResponse> getConnections(UUID organizationId) {
        List<VideoPlatformConnection> connections = connectionRepository
                .findByOrganizationIdOrderByPlatformAsc(organizationId);
        return connectionMapper.toResponseList(connections);
    }

    @Transactional(readOnly = true)
    public List<VideoPlatformConnectionResponse> getConnectedPlatforms(UUID organizationId) {
        List<VideoPlatformConnection> connections = connectionRepository
                .findConnectedByOrganizationId(organizationId);
        return connectionMapper.toResponseList(connections);
    }

    @Transactional(readOnly = true)
    public VideoPlatformConnectionResponse getConnection(UUID id, UUID organizationId) {
        VideoPlatformConnection connection = connectionRepository.findById(id)
                .filter(c -> c.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Connection not found: " + id));
        return connectionMapper.toResponse(connection);
    }

    @Transactional
    public VideoPlatformConnectionResponse connectPlatform(UUID organizationId, ConnectPlatformRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + organizationId));

        // Check if already connected
        Optional<VideoPlatformConnection> existing = connectionRepository
                .findByOrganizationIdAndPlatform(organizationId, request.getPlatform());

        VideoPlatformConnection connection;
        if (existing.isPresent()) {
            connection = existing.get();
        } else {
            connection = VideoPlatformConnection.builder()
                    .organization(organization)
                    .platform(request.getPlatform())
                    .build();
        }

        // Validate and store OAuth tokens
        if (request.getAccessToken() == null || request.getAccessToken().isBlank()) {
            throw new ValidationException("Access token is required");
        }

        connection.setAccessToken(request.getAccessToken());
        if (request.getRefreshToken() != null) {
            connection.setRefreshToken(request.getRefreshToken());
        }
        if (request.getTokenExpiresAt() != null) {
            connection.setTokenExpiresAt(request.getTokenExpiresAt());
        }
        if (request.getChannelId() != null) {
            connection.setChannelId(request.getChannelId());
        }
        if (request.getChannelName() != null) {
            connection.setChannelName(request.getChannelName());
        }
        if (request.getChannelUrl() != null) {
            connection.setChannelThumbnailUrl(request.getChannelUrl());
        }
        if (request.getProfileImageUrl() != null) {
            // Store as channel thumbnail if no dedicated field
            if (connection.getChannelThumbnailUrl() == null) {
                connection.setChannelThumbnailUrl(request.getProfileImageUrl());
            }
        }

        connection.setIsConnected(true);

        VideoPlatformConnection saved = connectionRepository.save(connection);
        log.info("Connected platform {} for organization {}", request.getPlatform(), organizationId);

        return connectionMapper.toResponse(saved);
    }

    @Transactional
    public void disconnectPlatform(UUID id, UUID organizationId) {
        VideoPlatformConnection connection = connectionRepository.findById(id)
                .filter(c -> c.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Connection not found: " + id));

        connection.setIsConnected(false);
        connection.setAccessToken(null);
        connection.setRefreshToken(null);
        connection.setTokenExpiresAt(null);
        connectionRepository.save(connection);

        log.info("Disconnected platform {} for organization {}", connection.getPlatform(), organizationId);
    }

    @Transactional
    public TestConnectionResponse testConnection(UUID id, UUID organizationId) {
        VideoPlatformConnection connection = connectionRepository.findById(id)
                .filter(c -> c.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Connection not found: " + id));

        // Simulate connection test
        boolean success = connection.getIsConnected() && connection.getAccessToken() != null;
        String message = success ? "Connection is healthy" : "Connection needs to be re-authenticated";

        if (success) {
            connection.setLastSyncAt(Instant.now());
            connectionRepository.save(connection);
        }

        return TestConnectionResponse.builder()
                .success(success)
                .message(message)
                .platform(connection.getPlatform())
                .channelName(connection.getChannelName())
                .testedAt(Instant.now())
                .build();
    }

    // ========== Video Publishing ==========

    @Transactional(readOnly = true)
    public Page<PublishedVideoResponse> getPublishedVideos(UUID organizationId, String platform, Pageable pageable) {
        Page<PublishedVideo> videos;
        if (platform != null && !platform.isBlank()) {
            videos = publishedVideoRepository.findByOrganizationIdAndPlatform(organizationId, platform, pageable);
        } else {
            videos = publishedVideoRepository.findByOrganizationIdOrderByPublishedAtDesc(organizationId, pageable);
        }
        return videos.map(publishedVideoMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public PublishedVideoResponse getPublishedVideo(UUID id, UUID organizationId) {
        PublishedVideo video = publishedVideoRepository.findById(id)
                .filter(v -> v.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Published video not found: " + id));
        return publishedVideoMapper.toResponse(video);
    }

    @Transactional(readOnly = true)
    public List<PublishedVideoResponse> getPublicationsForProject(UUID projectId, UUID organizationId) {
        List<PublishedVideo> videos = publishedVideoRepository.findByProjectIdOrderByPlatformAsc(projectId);
        return publishedVideoMapper.toResponseList(videos);
    }

    @Transactional
    public PublishedVideoResponse publishVideo(UUID organizationId, PublishVideoRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + organizationId));

        VideoProject project = projectRepository.findById(request.getProjectId())
                .filter(p -> p.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + request.getProjectId()));

        // Check if project has a video ready
        if (project.getOutputUrl() == null) {
            throw new ValidationException("Project does not have a generated video yet");
        }

        // Check platform connection
        VideoPlatformConnection connection = connectionRepository
                .findByOrganizationIdAndPlatform(organizationId, request.getPlatform())
                .filter(VideoPlatformConnection::getIsConnected)
                .orElseThrow(() -> new ValidationException("Platform " + request.getPlatform() + " is not connected"));

        // Check for existing publication
        Optional<PublishedVideo> existing = publishedVideoRepository
                .findByProjectIdAndPlatform(project.getId(), request.getPlatform());
        if (existing.isPresent()) {
            throw new ValidationException("Video already published to " + request.getPlatform());
        }

        // Create publication record
        PublishedVideo publication = PublishedVideo.builder()
                .project(project)
                .organization(organization)
                .connection(connection)
                .platform(request.getPlatform())
                .title(request.getTitle())
                .description(request.getDescription())
                .tags(request.getTags())
                .thumbnailUrl(request.getThumbnailUrl() != null ? request.getThumbnailUrl() : project.getOutputThumbnailUrl())
                .seoTitle(request.getSeoTitle())
                .seoDescription(request.getSeoDescription())
                .category(request.getCategory())
                .playlistId(request.getPlaylistId())
                .visibility(request.getVisibility() != null ? request.getVisibility() : "PUBLIC")
                .scheduledAt(request.getScheduledAt())
                .status(request.getScheduledAt() != null ? "SCHEDULED" : "UPLOADING")
                .uploadProgress(0)
                .build();

        PublishedVideo saved = publishedVideoRepository.save(publication);

        // Start async upload if not scheduled
        if (request.getScheduledAt() == null) {
            processVideoUpload(saved);
        }

        log.info("Publishing video {} to {} for organization {}",
                project.getId(), request.getPlatform(), organizationId);

        return publishedVideoMapper.toResponse(saved);
    }

    @Async
    protected void processVideoUpload(PublishedVideo publication) {
        try {
            log.info("Starting upload for publication {}", publication.getId());

            // Simulate upload progress
            updateUploadProgress(publication, 20);
            Thread.sleep(500);
            updateUploadProgress(publication, 50);
            Thread.sleep(500);
            updateUploadProgress(publication, 80);
            Thread.sleep(500);

            // Mark as published
            String platformVideoId = "VID_" + UUID.randomUUID().toString().substring(0, 8);
            String platformUrl = getPlatformUrl(publication.getPlatform(), platformVideoId);

            publication.markPublished(platformVideoId, platformUrl);
            publishedVideoRepository.save(publication);

            log.info("Completed upload for publication {}", publication.getId());
        } catch (Exception e) {
            log.error("Failed upload for publication {}: {}", publication.getId(), e.getMessage());
            publication.markFailed(e.getMessage());
            publishedVideoRepository.save(publication);
        }
    }

    private void updateUploadProgress(PublishedVideo publication, int progress) {
        publication.setUploadProgress(progress);
        publishedVideoRepository.save(publication);
    }

    private String getPlatformUrl(String platform, String videoId) {
        return switch (platform.toUpperCase()) {
            case "YOUTUBE" -> "https://youtube.com/watch?v=" + videoId;
            case "YOUTUBE_SHORTS" -> "https://youtube.com/shorts/" + videoId;
            case "TIKTOK" -> "https://tiktok.com/@user/video/" + videoId;
            case "INSTAGRAM_REELS" -> "https://instagram.com/reel/" + videoId;
            case "LINKEDIN" -> "https://linkedin.com/posts/" + videoId;
            default -> "https://platform.com/video/" + videoId;
        };
    }

    @Transactional
    public PublishedVideoResponse republishVideo(UUID id, UUID organizationId) {
        PublishedVideo publication = publishedVideoRepository.findById(id)
                .filter(v -> v.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Published video not found: " + id));

        if (!publication.getStatus().equals("FAILED")) {
            throw new ValidationException("Can only republish failed videos");
        }

        publication.setStatus("UPLOADING");
        publication.setUploadProgress(0);
        publication.setErrorMessage(null);
        publishedVideoRepository.save(publication);

        processVideoUpload(publication);

        return publishedVideoMapper.toResponse(publication);
    }

    @Transactional
    public void unpublishVideo(UUID id, UUID organizationId) {
        PublishedVideo publication = publishedVideoRepository.findById(id)
                .filter(v -> v.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Published video not found: " + id));

        // In production: call platform API to remove video
        publication.setStatus("REMOVED");
        publishedVideoRepository.save(publication);

        log.info("Unpublished video {} from {} for organization {}",
                id, publication.getPlatform(), organizationId);
    }

    @Transactional(readOnly = true)
    public PublishStatusResponse getPublishStatus(UUID id, UUID organizationId) {
        PublishedVideo publication = publishedVideoRepository.findById(id)
                .filter(v -> v.getOrganization().getId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Published video not found: " + id));

        return PublishStatusResponse.builder()
                .id(publication.getId())
                .projectId(publication.getProject().getId())
                .platform(publication.getPlatform())
                .status(publication.getStatus())
                .uploadProgress(publication.getUploadProgress())
                .platformVideoId(publication.getPlatformVideoId())
                .platformUrl(publication.getPlatformUrl())
                .errorMessage(publication.getErrorMessage())
                .publishedAt(publication.getPublishedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public List<PublishedVideoResponse> getTopPerformingVideos(UUID organizationId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<PublishedVideo> videos = publishedVideoRepository
                .findTopPerformingByOrganizationId(organizationId, pageable);
        return publishedVideoMapper.toResponseList(videos);
    }

    // ========== DTOs ==========

    @lombok.Data
    @lombok.Builder
    public static class TestConnectionResponse {
        private Boolean success;
        private String message;
        private String platform;
        private String channelName;
        private Instant testedAt;
    }

    @lombok.Data
    @lombok.Builder
    public static class PublishStatusResponse {
        private UUID id;
        private UUID projectId;
        private String platform;
        private String status;
        private Integer uploadProgress;
        private String platformVideoId;
        private String platformUrl;
        private String errorMessage;
        private Instant publishedAt;
    }
}
