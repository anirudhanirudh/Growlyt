package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Request DTO for creating email sequence.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateEmailSequenceRequest {

    @NotBlank(message = "Name is required")
    private String name;

    private String description;
    private String sequenceType;

    @NotEmpty(message = "At least one step is required")
    private List<SequenceStep> steps;

    private SequenceSettings settings;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SequenceStep {
        private Integer stepNumber;
        private Integer delayDays;
        private String subject;
        private String body;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SequenceSettings {
        private Map<String, Object> sendWindow;
        private String timezone;
        private Boolean stopOnReply;
        private Boolean stopOnMeetingBooked;
    }
}
