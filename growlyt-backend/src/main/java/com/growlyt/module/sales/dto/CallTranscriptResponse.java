package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for call transcript.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallTranscriptResponse {
    private UUID callId;
    private TranscriptData transcript;
    private String summary;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TranscriptData {
        private String fullText;
        private List<Segment> segments;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Segment {
        private String speaker;
        private String text;
        private Double startTime;
        private Double endTime;
        private BigDecimal sentiment;
    }
}
