package com.growlyt.module.ads.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CreateAdRequest {
    @NotNull(message = "Ad set ID is required")
    private UUID adSetId;

    @NotBlank(message = "Ad name is required")
    private String name;

    @NotBlank(message = "Ad format is required")
    private String adFormat;

    private UUID creativeId;

    private List<String> headlines;
    private List<String> descriptions;

    @NotBlank(message = "Final URL is required")
    private String finalUrl;

    private String displayUrl;
    private String trackingUrl;

    private String ctaType;
}
