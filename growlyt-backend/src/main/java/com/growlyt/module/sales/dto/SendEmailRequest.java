package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for sending a single email.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendEmailRequest {

    @NotNull(message = "Lead ID is required")
    private UUID salesLeadId;

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Body is required")
    private String bodyHtml;

    private String bodyText;

    @NotBlank(message = "From email is required")
    @Email(message = "Invalid from email format")
    private String fromEmail;

    private String fromName;

    private Instant scheduledAt;
    private Map<String, Object> personalizationData;
}
