package com.growlyt.module.lead.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * Public lead capture request DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Public lead capture request")
public class LeadCaptureRequest {

    @NotNull(message = "Form ID is required")
    @Schema(description = "Form ID", required = true)
    private UUID formId;

    @NotNull(message = "Form data is required")
    @Schema(description = "Form submission data", required = true)
    private Map<String, Object> data;

    @Schema(description = "Page URL where form was submitted")
    private String pageUrl;

    @Schema(description = "Referrer URL")
    private String referrerUrl;

    @Schema(description = "User agent string")
    private String userAgent;

    @Schema(description = "UTM source")
    private String utmSource;

    @Schema(description = "UTM medium")
    private String utmMedium;

    @Schema(description = "UTM campaign")
    private String utmCampaign;

    @Schema(description = "UTM content")
    private String utmContent;

    @Schema(description = "UTM term")
    private String utmTerm;
}
