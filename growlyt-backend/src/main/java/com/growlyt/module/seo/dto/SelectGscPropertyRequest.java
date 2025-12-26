package com.growlyt.module.seo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SelectGscPropertyRequest {
    @NotBlank(message = "Property URL is required")
    private String propertyUrl;

    private String propertyType; // DOMAIN or URL_PREFIX
}
