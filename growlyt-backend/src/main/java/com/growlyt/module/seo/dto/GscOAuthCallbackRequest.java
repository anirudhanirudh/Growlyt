package com.growlyt.module.seo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GscOAuthCallbackRequest {
    @NotBlank(message = "Authorization code is required")
    private String code;

    @NotBlank(message = "State is required")
    private String state;
}
