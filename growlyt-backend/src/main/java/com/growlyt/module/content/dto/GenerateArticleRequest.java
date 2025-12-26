package com.growlyt.module.content.dto;

import com.growlyt.module.content.entity.ContentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateArticleRequest {
    // Either briefId or targetKeywordId must be provided
    private UUID briefId;
    private UUID targetKeywordId;
    private ContentType contentType;

    private GenerationOptions options;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerationOptions {
        private String tone;
        private Integer targetWordCount;
        private Boolean includeImages;
        private String imageStyle;
        private Boolean includeFaq;
        private Integer faqCount;
        private Boolean includeStats;
        private Boolean citeSources;
        private Boolean internalLinkingEnabled;
        private Map<String, Object> customSettings;
    }
}
