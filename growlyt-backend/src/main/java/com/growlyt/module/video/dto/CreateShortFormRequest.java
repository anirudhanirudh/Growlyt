package com.growlyt.module.video.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
public class CreateShortFormRequest {

    private UUID sourceArticleId;

    @NotBlank(message = "Hook text is required")
    @Size(max = 500, message = "Hook text must be at most 500 characters")
    private String hookText;

    @NotBlank(message = "Script is required")
    @Size(max = 2000, message = "Script must be at most 2000 characters")
    private String script;

    @NotEmpty(message = "At least one target platform is required")
    private List<String> targetPlatforms;

    private String videoFormat;
    private Integer targetDurationSeconds;

    private UUID avatarId;
    private UUID voiceId;

    private String captionStyle;
    private String musicStyle;

    private Instant scheduledAt;
}
