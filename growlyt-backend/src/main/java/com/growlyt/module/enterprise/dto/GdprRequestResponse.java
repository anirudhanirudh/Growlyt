package com.growlyt.module.enterprise.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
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
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "GDPR request response")
public class GdprRequestResponse {

    private UUID id;
    private String requestType;
    private String subjectEmail;
    private String subjectName;
    private String status;
    private Instant requestedAt;
    private Instant dueDate;
    private Instant completedAt;
    private String completedByName;
    private String resultFileUrl;
    private String notes;
    private long daysRemaining;
    private boolean isOverdue;
}
