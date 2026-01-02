package com.growlyt.module.differentiation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

/**
 * Request DTO for agency partner application.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgencyPartnerApplicationRequest {

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Contact name is required")
    private String contactName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    private String phone;

    @URL(message = "Website must be a valid URL")
    private String website;

    // Address
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    private String postalCode;

    // Application details
    private String expectedClients;
    private String agencyFocus;
    private String currentTools;
    private String howDidYouHear;
}
