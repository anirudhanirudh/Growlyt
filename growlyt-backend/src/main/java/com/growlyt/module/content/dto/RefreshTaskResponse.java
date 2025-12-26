package com.growlyt.module.content.dto;

import com.growlyt.module.content.entity.ContentRefreshTask;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTaskResponse {
    private UUID id;
    private ArticleSummary article;
    private String triggerType;
    private Map<String, Object> triggerDetails;
    private Integer priority;
    private Integer impactScore;
    private List<ContentRefreshTask.RefreshRecommendation> recommendations;
    private String status;
    private UUID assignedToId;
    private Map<String, Object> beforeMetrics;
    private Map<String, Object> afterMetrics;
    private Instant completedAt;
    private Instant createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleSummary {
        private UUID id;
        private String title;
        private String url;
        private Instant publishedAt;
    }
}
