package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for recording consent.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecordConsentRequest {
    private String phone;
    private String email;

    private Boolean callConsent;
    private Boolean smsConsent;
    private Boolean emailConsent;
    private Boolean tcpaConsent;
    private String tcpaConsentText;

    private String source;
}
