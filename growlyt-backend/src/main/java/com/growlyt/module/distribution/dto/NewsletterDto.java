package com.growlyt.module.distribution.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTOs for Newsletter operations.
 */
public class NewsletterDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Newsletter response")
    public static class Response {
        private UUID id;
        private UUID emailIntegrationId;
        private String platformName;
        private String name;
        private String subject;
        private String previewText;
        private String fromName;
        private String fromEmail;
        private String replyTo;
        private String contentHtml;
        private List<ContentBlock> contentBlocks;
        private List<String> includedArticles;
        private String status;
        private Instant scheduledAt;
        private Instant sentAt;
        private String recipientListId;
        private String recipientListName;
        private Integer recipientCount;
        private SendMetrics metrics;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Content block for newsletter")
    public static class ContentBlock {
        private String id;
        private String type; // heading, text, image, button, divider, article, spacer
        private String content;
        private Map<String, Object> settings;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Send metrics")
    public static class SendMetrics {
        private int recipientCount;
        private int delivered;
        private int bounced;
        private int opened;
        private int uniqueOpens;
        private int clicked;
        private int uniqueClicks;
        private int unsubscribed;
        private BigDecimal openRate;
        private BigDecimal clickRate;
        private BigDecimal clickToOpenRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Create newsletter request")
    public static class CreateRequest {
        @NotBlank(message = "Name is required")
        private String name;

        @NotBlank(message = "Subject is required")
        private String subject;

        private String previewText;
        private String fromName;
        private String fromEmail;
        private String replyTo;
        private UUID emailIntegrationId;
        private String recipientListId;
        private List<ContentBlock> contentBlocks;
        private List<UUID> includedArticleIds;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Update newsletter request")
    public static class UpdateRequest {
        private String name;
        private String subject;
        private String previewText;
        private String fromName;
        private String fromEmail;
        private String replyTo;
        private String recipientListId;
        private List<ContentBlock> contentBlocks;
        private List<UUID> includedArticleIds;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Schedule newsletter request")
    public static class ScheduleRequest {
        private Instant scheduledAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Send test request")
    public static class SendTestRequest {
        private List<String> recipients;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Newsletter list response")
    public static class ListResponse {
        private List<Response> items;
        private int page;
        private int size;
        private long total;
        private int totalPages;
        private Summary summary;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Newsletter summary")
    public static class Summary {
        private int drafts;
        private int scheduled;
        private int sent;
        private BigDecimal avgOpenRate;
        private BigDecimal avgClickRate;
        private int totalRecipients;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Article for newsletter inclusion")
    public static class ArticleOption {
        private UUID id;
        private String title;
        private String excerpt;
        private String featuredImageUrl;
        private String publishedDate;
        private String url;
    }
}
