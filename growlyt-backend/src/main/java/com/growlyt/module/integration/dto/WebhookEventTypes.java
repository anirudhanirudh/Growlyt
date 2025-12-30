package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for available webhook event types.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Webhook event types")
public class WebhookEventTypes {

    @Schema(description = "Event categories")
    private List<EventCategory> categories;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Event category")
    public static class EventCategory {
        @Schema(description = "Category name")
        private String name;

        @Schema(description = "Category key")
        private String key;

        @Schema(description = "Events in this category")
        private List<EventType> events;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Event type")
    public static class EventType {
        @Schema(description = "Event key")
        private String key;

        @Schema(description = "Event name")
        private String name;

        @Schema(description = "Event description")
        private String description;
    }

    /**
     * Get default event types.
     */
    public static WebhookEventTypes getDefaultEventTypes() {
        return WebhookEventTypes.builder()
                .categories(List.of(
                        EventCategory.builder()
                                .name("Lead Events")
                                .key("lead")
                                .events(List.of(
                                        EventType.builder().key("lead.created").name("Lead Created").description("Triggered when a new lead is captured").build(),
                                        EventType.builder().key("lead.updated").name("Lead Updated").description("Triggered when a lead is updated").build(),
                                        EventType.builder().key("lead.scored").name("Lead Scored").description("Triggered when lead score changes").build(),
                                        EventType.builder().key("lead.converted").name("Lead Converted").description("Triggered when a lead is converted").build(),
                                        EventType.builder().key("lead.deleted").name("Lead Deleted").description("Triggered when a lead is deleted").build()
                                ))
                                .build(),
                        EventCategory.builder()
                                .name("Content Events")
                                .key("content")
                                .events(List.of(
                                        EventType.builder().key("content.created").name("Content Created").description("Triggered when content is created").build(),
                                        EventType.builder().key("content.published").name("Content Published").description("Triggered when content is published").build(),
                                        EventType.builder().key("content.updated").name("Content Updated").description("Triggered when content is updated").build()
                                ))
                                .build(),
                        EventCategory.builder()
                                .name("Keyword Events")
                                .key("keyword")
                                .events(List.of(
                                        EventType.builder().key("keyword.ranked").name("Keyword Ranked").description("Triggered when a keyword reaches top 10").build(),
                                        EventType.builder().key("keyword.lost").name("Keyword Lost").description("Triggered when a keyword drops from top 10").build()
                                ))
                                .build(),
                        EventCategory.builder()
                                .name("Report Events")
                                .key("report")
                                .events(List.of(
                                        EventType.builder().key("report.generated").name("Report Generated").description("Triggered when a report is generated").build()
                                ))
                                .build(),
                        EventCategory.builder()
                                .name("Subscription Events")
                                .key("subscription")
                                .events(List.of(
                                        EventType.builder().key("subscription.created").name("Subscription Created").description("Triggered when a subscription is created").build(),
                                        EventType.builder().key("subscription.updated").name("Subscription Updated").description("Triggered when subscription changes").build(),
                                        EventType.builder().key("subscription.canceled").name("Subscription Canceled").description("Triggered when subscription is canceled").build()
                                ))
                                .build()
                ))
                .build();
    }
}
