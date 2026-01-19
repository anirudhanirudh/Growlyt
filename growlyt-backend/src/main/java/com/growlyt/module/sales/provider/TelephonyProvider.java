package com.growlyt.module.sales.provider;

import java.util.List;
import java.util.Map;

/**
 * Interface for Telephony providers.
 * Supports Twilio and self-hosted Asterisk.
 */
public interface TelephonyProvider {

    /**
     * Provider code (e.g., TWILIO, ASTERISK)
     */
    String getProviderCode();

    /**
     * Cost per minute in cents
     */
    double getCostPerMinute();

    /**
     * Initiate an outbound call
     */
    CallInitResult initiateCall(CallInitRequest request);

    /**
     * End an active call
     */
    void endCall(String callId);

    /**
     * Transfer call to a human
     */
    void transferCall(String callId, String transferNumber);

    /**
     * Drop a voicemail
     */
    void dropVoicemail(String callId, String audioUrl);

    /**
     * Get call status
     */
    CallStatus getCallStatus(String callId);

    /**
     * Get call recording URL
     */
    String getRecordingUrl(String callId);

    /**
     * List available phone numbers
     */
    List<PhoneNumber> listPhoneNumbers();

    /**
     * Test connectivity to the provider
     */
    boolean testConnection();

    // Request/Response records

    record CallInitRequest(
            String fromNumber,
            String toNumber,
            String webhookUrl,
            int maxDurationSeconds,
            boolean recordCall,
            Map<String, Object> metadata
    ) {}

    record CallInitResult(
            String callId,
            String status,
            String fromNumber,
            String toNumber
    ) {}

    record CallStatus(
            String callId,
            String status,
            String outcome,
            int durationSeconds,
            boolean answered,
            boolean recordingAvailable
    ) {}

    record PhoneNumber(
            String number,
            String friendlyName,
            String country,
            boolean smsCapable,
            boolean voiceCapable
    ) {}
}
