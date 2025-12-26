package com.growlyt.module.content.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplyRefreshRequest {
    private Boolean autoRefresh;
    private RefreshOptions refreshOptions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefreshOptions {
        private Boolean updateTitle;
        private Boolean expandContent;
        private Boolean updateStats;
        private Boolean improveReadability;
        private Boolean addInternalLinks;
    }
}
