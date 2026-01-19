package com.growlyt.module.video.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class PublishedVideoResponse {
    private UUID id;
    private UUID projectId;
    private String projectTitle;

    private String platform;
    private String platformVideoId;
    private String platformUrl;

    private String title;
    private String description;
    private List<String> tags;
    private String thumbnailUrl;

    private String seoTitle;
    private String seoDescription;
    private String category;
    private String playlistId;

    private String visibility;
    private Instant scheduledAt;

    private String status;
    private Integer uploadProgress;
    private Instant publishedAt;
    private String errorMessage;

    private Integer viewCount;
    private Integer likeCount;
    private Integer dislikeCount;
    private Integer commentCount;
    private Integer shareCount;
    private Long watchTimeSeconds;
    private Double watchTimeHours;
    private Integer avgViewDurationSeconds;
    private BigDecimal avgViewPercentage;
    private BigDecimal clickThroughRate;
    private Integer impressions;

    private Integer subscribersGained;
    private Integer subscribersLost;
    private Integer netSubscribers;

    private Double engagementRate;

    private Instant lastSyncedAt;
    private Instant createdAt;
    private Instant updatedAt;
}
