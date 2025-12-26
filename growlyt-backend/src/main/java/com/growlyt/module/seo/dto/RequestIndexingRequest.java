package com.growlyt.module.seo.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class RequestIndexingRequest {
    @NotEmpty(message = "URLs are required")
    private List<String> urls;
}
