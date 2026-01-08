package com.growlyt.module.external.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTOs for Embeddable Forms (BE-347).
 */
public class EmbedFormDto {

    // ===== FORM DTOs =====

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateFormRequest {
        @NotBlank(message = "Form name is required")
        @Size(max = 255)
        private String name;

        private String formType; // LEAD_CAPTURE, NEWSLETTER, CONTACT, SURVEY

        @NotEmpty(message = "At least one field is required")
        private List<Map<String, Object>> fields;

        private Map<String, Object> styling;
        private Map<String, Object> settings;
        private List<String> allowedDomains;
        private UUID externalSiteId;
        private String webhookUrl;
        private Boolean emailNotification;
        private List<String> notificationEmails;
        private String successMessage;
        private String redirectUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateFormRequest {
        private String name;
        private String formType;
        private List<Map<String, Object>> fields;
        private Map<String, Object> styling;
        private Map<String, Object> settings;
        private List<String> allowedDomains;
        private Boolean isActive;
        private String webhookUrl;
        private Boolean emailNotification;
        private List<String> notificationEmails;
        private String successMessage;
        private String redirectUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class FormResponse {
        private UUID id;
        private UUID organizationId;
        private UUID externalSiteId;
        private String name;
        private String formType;
        private List<Map<String, Object>> fields;
        private Map<String, Object> styling;
        private Map<String, Object> settings;
        private String embedCode;
        private String embedScriptUrl;
        private List<String> allowedDomains;
        private Boolean isActive;
        private Integer submissionCount;
        private Integer viewCount;
        private BigDecimal conversionRate;
        private String webhookUrl;
        private Boolean emailNotification;
        private List<String> notificationEmails;
        private String successMessage;
        private String redirectUrl;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmbedCodeResponse {
        private UUID formId;
        private String htmlEmbed;
        private String scriptEmbed;
        private String iframeEmbed;
        private String embedScriptUrl;
        private Map<String, String> installationGuide;
    }

    // ===== LEAD DTOs =====

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubmitLeadRequest {
        @Email(message = "Valid email is required")
        private String email;

        private String firstName;
        private String lastName;
        private String phone;
        private String company;
        private Map<String, Object> formData;

        // Tracking (optional, can be captured server-side)
        private String sourceUrl;
        private String sourcePage;
        private String referrer;
        private String utmSource;
        private String utmMedium;
        private String utmCampaign;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubmitLeadResponse {
        private UUID leadId;
        private Boolean success;
        private String message;
        private String redirectUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class LeadResponse {
        private UUID id;
        private UUID organizationId;
        private UUID externalSiteId;
        private UUID embedFormId;
        private String email;
        private String firstName;
        private String lastName;
        private String fullName;
        private String phone;
        private String company;
        private String sourceUrl;
        private String sourcePage;
        private String referrer;
        private String utmSource;
        private String utmMedium;
        private String utmCampaign;
        private Map<String, Object> formData;
        private String deviceType;
        private String country;
        private String city;
        private String status;
        private Integer score;
        private Boolean syncedToCrm;
        private String crmLeadId;
        private Boolean syncedToMainLeads;
        private UUID mainLeadId;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateLeadRequest {
        private String status;
        private Integer score;
        private String firstName;
        private String lastName;
        private String phone;
        private String company;
    }

    // ===== ANALYTICS DTOs =====

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FormsSummary {
        private Integer totalForms;
        private Integer activeForms;
        private Long totalSubmissions;
        private Long totalViews;
        private BigDecimal avgConversionRate;
        private Map<String, Integer> byFormType;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LeadsSummary {
        private Long totalLeads;
        private Map<String, Long> byStatus;
        private Long syncedToCrm;
        private Long syncedToMainLeads;
        private Long newLeadsToday;
        private Long newLeadsThisWeek;
        private List<LeadsByDay> leadsTrend;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LeadsByDay {
        private String date;
        private Long count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FormAnalytics {
        private UUID formId;
        private String formName;
        private Integer views;
        private Integer submissions;
        private BigDecimal conversionRate;
        private List<LeadsByDay> submissionsTrend;
        private Map<String, Long> leadsBySource;
        private Map<String, Long> leadsByDevice;
        private Map<String, Long> leadsByCountry;
    }

    // ===== FIELD DEFINITION =====

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FormFieldDefinition {
        private String name;
        private String type; // text, email, phone, textarea, select, checkbox, radio, hidden
        private String label;
        private String placeholder;
        private Boolean required;
        private String validation; // regex pattern
        private String errorMessage;
        private List<String> options; // for select/radio/checkbox
        private String defaultValue;
        private Integer maxLength;
        private Integer minLength;
        private Map<String, Object> attributes;
    }
}
