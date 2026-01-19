package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for creating a sales lead.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSalesLeadRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    private String phone;
    private String firstName;
    private String lastName;
    private String company;
    private String jobTitle;

    private String source;
    private Map<String, Object> sourceDetails;

    private Map<String, Object> customFields;
    private List<String> tags;

    private UUID assignedAgentId;
    private UUID assignedUserId;

    // Options
    private boolean validateImmediately;
    private boolean enrichAfterValidation;
}
