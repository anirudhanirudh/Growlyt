package com.growlyt.module.lead.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.lead.dto.LeadCaptureRequest;
import com.growlyt.module.lead.dto.LeadCaptureResponse;
import com.growlyt.module.lead.service.CaptureFormService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Public controller for lead capture (no authentication required).
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/leads")
@RequiredArgsConstructor
@Tag(name = "Lead Capture", description = "Public lead capture API")
public class LeadCaptureController {

    private final CaptureFormService captureFormService;

    /**
     * Public endpoint for capturing leads from forms.
     * This endpoint does NOT require authentication.
     */
    @PostMapping("/capture")
    @Operation(summary = "Capture lead", description = "Public endpoint to capture lead from form submission")
    public ResponseEntity<ApiResponse<LeadCaptureResponse>> captureLead(
            @Valid @RequestBody LeadCaptureRequest request,
            HttpServletRequest httpRequest) {

        String ipAddress = getClientIpAddress(httpRequest);
        log.info("Processing lead capture from form {} from IP {}", request.getFormId(), ipAddress);

        LeadCaptureResponse response = captureFormService.processSubmission(request, ipAddress);

        if (response.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.success(response, response.getMessage()));
        } else {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("CAPTURE_FAILED", response.getMessage()));
        }
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }
}
