package com.growlyt.module.website.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for updating a media asset.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMediaAssetRequest {

    @Size(max = 255, message = "File name must be at most 255 characters")
    private String fileName;

    @Size(max = 500, message = "Alt text must be at most 500 characters")
    private String altText;

    @Size(max = 100, message = "Folder name must be at most 100 characters")
    private String folder;

    private List<String> tags;

    private Map<String, Object> metadata;

    // Move to a different website
    private UUID websiteId;
}
