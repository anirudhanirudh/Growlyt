package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.LeadSourceType;
import com.growlyt.module.lead.entity.LeadStatus;
import io.swagger.v3.oas.annotations.media.Schema;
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
 * Create lead request DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create lead request")
public class CreateLeadRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Schema(description = "Email address", required = true)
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

    @Schema(description = "Source type")
    private LeadSourceType sourceType;

    @Schema(description = "Source detail")
    private String sourceDetail;

    @Schema(description = "Source URL")
    private String sourceUrl;

    @Schema(description = "UTM source")
    private String utmSource;

    @Schema(description = "UTM medium")
    private String utmMedium;

    @Schema(description = "UTM campaign")
    private String utmCampaign;

    @Schema(description = "UTM content")
    private String utmContent;

    @Schema(description = "UTM term")
    private String utmTerm;

    @Schema(description = "Referrer URL")
    private String referrerUrl;

    @Schema(description = "Initial status")
    private LeadStatus status;

    @Schema(description = "Assign to user ID")
    private UUID assignedTo;

    @Schema(description = "Tags to add")
    private List<String> tags;

    @Schema(description = "Custom fields")
    private Map<String, Object> customFields;

    @Schema(description = "Nurture sequence ID to enroll")
    private UUID nurtureSequenceId;
}
