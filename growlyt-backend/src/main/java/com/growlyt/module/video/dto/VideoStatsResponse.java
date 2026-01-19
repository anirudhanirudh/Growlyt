package com.growlyt.module.video.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class VideoStatsResponse {
    private Long totalProjects;
    private Long draftProjects;
    private Long readyProjects;
    private Long publishedProjects;
    private Long generatingProjects;

    private Long totalDurationSeconds;
    private Double totalDurationHours;

    private Long totalViews;
    private Long totalWatchTimeSeconds;
    private Double totalWatchTimeHours;
    private Long totalEngagements;

    private Integer connectedPlatforms;

    private Map<String, Long> projectsByType;
    private Map<String, Long> projectsByStatus;
}
