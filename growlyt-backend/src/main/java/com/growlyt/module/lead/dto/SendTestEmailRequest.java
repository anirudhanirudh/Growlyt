package com.growlyt.module.lead.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * Send test email request DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Send test email request")
public class SendTestEmailRequest {

    @NotBlank(message = "Email address is required")
    @Email(message = "Invalid email format")
    @Schema(description = "Email address to send test to", required = true)
    private String email;

    @Schema(description = "Lead ID to use for test data")
    private UUID leadId;

    @Schema(description = "Custom sample data for test")
    private Map<String, String> sampleData;
}
