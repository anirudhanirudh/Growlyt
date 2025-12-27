package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.LeadStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Update lead request DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Update lead request")
public class UpdateLeadRequest {

    @Email(message = "Invalid email format")
    @Schema(description = "Email address")
    private String email;

    @Schema(description = "First name")
    private String firstName;

    @Schema(description = "Last name")
    private String lastName;

    @Schema(description = "Phone number")
    private String phone;

    @Schema(description = "Company name")
    private String company;

    @Schema(description = "Job title")
    private String jobTitle;

    @Schema(description = "City")
    private String city;

    @Schema(description = "State")
    private String state;

    @Schema(description = "Country")
    private String country;

    @Schema(description = "Timezone")
    private String timezone;

    @Schema(description = "Lead status")
    private LeadStatus status;

    @Schema(description = "Assign to user ID")
    private UUID assignedTo;

    @Schema(description = "Tags (replaces existing)")
    private List<String> tags;

    @Schema(description = "Custom fields (merged with existing)")
    private Map<String, Object> customFields;
}
