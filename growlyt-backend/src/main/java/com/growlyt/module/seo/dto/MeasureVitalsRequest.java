package com.growlyt.module.seo.dto;

import com.growlyt.module.seo.entity.DeviceType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class MeasureVitalsRequest {
    @NotNull(message = "Website ID is required")
    private UUID websiteId;

    private String url; // If null, measures homepage

    private DeviceType deviceType = DeviceType.DESKTOP;
}
