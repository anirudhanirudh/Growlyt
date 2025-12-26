package com.growlyt.module.content.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleVersionResponse {
    private UUID id;
    private Integer version;
    private String title;
    private String changeSummary;
    private Instant createdAt;
}
