package com.growlyt.module.enterprise.service;

import com.growlyt.common.dto.PagedResponse;
import com.growlyt.common.exception.*;
import com.growlyt.module.enterprise.dto.*;
import com.growlyt.module.enterprise.entity.GdprRequest;
import com.growlyt.module.enterprise.repository.GdprRequestRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for GDPR compliance operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GdprService {

    private final GdprRequestRepository gdprRequestRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final EnterpriseAuditService auditService;

    /**
     * Get GDPR dashboard with statistics.
     */
    @Transactional(readOnly = true)
    public GdprDashboardResponse getDashboard(UUID organizationId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, "compliance.view");

        // Get statistics
        long totalRequests = gdprRequestRepository.countByOrganization_IdAndStatus(organizationId, null);
        long pendingRequests = gdprRequestRepository.countPendingByOrganizationId(organizationId);
        long overdueRequests = gdprRequestRepository.countOverdueByOrganizationId(organizationId, Instant.now());

        // Get recent requests
        Page<GdprRequest> recentPage = gdprRequestRepository.findByOrganization_IdOrderByRequestedAtDesc(
                organizationId, Pageable.ofSize(5));

        List<GdprRequestResponse> recentRequests = recentPage.getContent().stream()
                .map(this::mapToGdprRequestResponse)
                .collect(Collectors.toList());

        // Build compliance status
        List<String> warnings = new java.util.ArrayList<>();
        List<String> recommendations = new java.util.ArrayList<>();

        if (overdueRequests > 0) {
            warnings.add("You have " + overdueRequests + " overdue GDPR request(s)");
        }
        if (pendingRequests > 5) {
            recommendations.add("Consider allocating more resources to process GDPR requests");
        }

        return GdprDashboardResponse.builder()
                .summary(GdprDashboardResponse.Summary.builder()
                        .totalRequests((int) totalRequests)
                        .pendingRequests((int) pendingRequests)
                        .overdueRequests((int) overdueRequests)
                        .completedThisMonth(0) // Would calculate from actual data
                        .averageResponseTimeDays(5.0) // Would calculate from actual data
                        .build())
                .recentRequests(recentRequests)
                .cookieSettings(GdprDashboardResponse.CookieConsentSettings.builder()
                        .enabled(true)
                        .consentMessage("We use cookies to improve your experience")
                        .cookieCategories(List.of("essential", "analytics", "marketing"))
                        .requireExplicitConsent(true)
                        .privacyPolicyUrl("/privacy")
                        .build())
                .dataRetention(GdprDashboardResponse.DataRetentionSettings.builder()
                        .auditLogRetentionDays(730)
                        .sessionLogRetentionDays(90)
                        .leadDataRetentionDays(365)
                        .build())
                .complianceStatus(GdprDashboardResponse.ComplianceStatus.builder()
                        .gdprCompliant(overdueRequests == 0)
                        .ccpaCompliant(true)
                        .warnings(warnings)
                        .recommendations(recommendations)
                        .build())
                .build();
    }

    /**
     * Get GDPR requests.
     */
    @Transactional(readOnly = true)
    public PagedResponse<GdprRequestResponse> getRequests(UUID organizationId, UUID userId,
                                                           String status, Pageable pageable) {
        getOrganizationWithPermission(organizationId, userId, "compliance.view");

        Page<GdprRequest> page;
        if (status != null && !status.isEmpty()) {
            page = gdprRequestRepository.findByOrganization_IdAndStatusOrderByRequestedAtDesc(
                    organizationId, status, pageable);
        } else {
            page = gdprRequestRepository.findByOrganization_IdOrderByRequestedAtDesc(organizationId, pageable);
        }

        return PagedResponse.from(page.map(this::mapToGdprRequestResponse));
    }

    /**
     * Create data export request.
     */
    @Transactional
    public GdprRequestResponse createExportRequest(UUID organizationId, GdprExportRequest request, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "compliance.manage");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Check for existing pending request
        if (gdprRequestRepository.existsByOrganization_IdAndSubjectEmailAndStatusIn(
                organizationId, request.getSubjectEmail(), List.of("pending", "in_progress"))) {
            throw new ConflictException("A request for this email is already pending");
        }

        GdprRequest gdprRequest = GdprRequest.builder()
                .organization(org)
                .requestType("export")
                .subjectEmail(request.getSubjectEmail().toLowerCase())
                .subjectName(request.getSubjectName())
                .status("pending")
                .dueDate(Instant.now().plus(30, ChronoUnit.DAYS))
                .notes(request.getNotes())
                .build();

        gdprRequest = gdprRequestRepository.save(gdprRequest);

        auditService.logAction(org, user, "gdpr.export_request", "GdprRequest", gdprRequest.getId(),
                request.getSubjectEmail(), null);

        log.info("GDPR export request created for {} in organization {}", request.getSubjectEmail(), organizationId);

        return mapToGdprRequestResponse(gdprRequest);
    }

    /**
     * Create data deletion request.
     */
    @Transactional
    public GdprRequestResponse createDeleteRequest(UUID organizationId, GdprDeleteRequest request, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "compliance.manage");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Check for existing pending request
        if (gdprRequestRepository.existsByOrganization_IdAndSubjectEmailAndStatusIn(
                organizationId, request.getSubjectEmail(), List.of("pending", "in_progress"))) {
            throw new ConflictException("A request for this email is already pending");
        }

        GdprRequest gdprRequest = GdprRequest.builder()
                .organization(org)
                .requestType("delete")
                .subjectEmail(request.getSubjectEmail().toLowerCase())
                .subjectName(request.getSubjectName())
                .status("pending")
                .dueDate(Instant.now().plus(30, ChronoUnit.DAYS))
                .notes(request.getNotes())
                .metadata(Map.of("scope", request.getScope(), "reason", request.getReason() != null ? request.getReason() : ""))
                .build();

        gdprRequest = gdprRequestRepository.save(gdprRequest);

        auditService.logAction(org, user, "gdpr.delete_request", "GdprRequest", gdprRequest.getId(),
                request.getSubjectEmail(), Map.of("scope", request.getScope()));

        log.info("GDPR delete request created for {} in organization {}", request.getSubjectEmail(), organizationId);

        return mapToGdprRequestResponse(gdprRequest);
    }

    /**
     * Update GDPR request status.
     */
    @Transactional
    public GdprRequestResponse updateRequest(UUID organizationId, UUID requestId, String status,
                                              String notes, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "compliance.manage");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        GdprRequest request = gdprRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("GdprRequest", "id", requestId));

        if (!request.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Request does not belong to this organization");
        }

        String oldStatus = request.getStatus();

        switch (status.toLowerCase()) {
            case "in_progress" -> request.startProcessing();
            case "completed" -> request.complete(user, null); // Would include result URL
            case "rejected" -> request.reject(user, notes);
            default -> throw new ValidationException("Invalid status: " + status)
                    .addFieldError("status", "Invalid status value", status);
        }

        if (notes != null) {
            request.setNotes(notes);
        }

        request = gdprRequestRepository.save(request);

        auditService.logAction(org, user, "gdpr.update_status", "GdprRequest", requestId,
                request.getSubjectEmail(), Map.of("oldStatus", oldStatus, "newStatus", status));

        return mapToGdprRequestResponse(request);
    }

    // Helper methods

    private Organization getOrganizationWithPermission(UUID organizationId, UUID userId, String permission) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        OrganizationMember member = memberRepository.findByOrganization_IdAndUser_Id(organizationId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this organization"));

        if (!member.hasPermission(permission) && !member.hasPermission("*")) {
            throw new ForbiddenException("You do not have permission to perform this action");
        }

        return org;
    }

    private GdprRequestResponse mapToGdprRequestResponse(GdprRequest request) {
        return GdprRequestResponse.builder()
                .id(request.getId())
                .requestType(request.getRequestType())
                .subjectEmail(request.getSubjectEmail())
                .subjectName(request.getSubjectName())
                .status(request.getStatus())
                .requestedAt(request.getRequestedAt())
                .dueDate(request.getDueDate())
                .completedAt(request.getCompletedAt())
                .completedByName(request.getCompletedBy() != null ? request.getCompletedBy().getFullName() : null)
                .resultFileUrl(request.getResultFileUrl())
                .notes(request.getNotes())
                .daysRemaining(request.getDaysRemaining())
                .isOverdue(request.isOverdue())
                .build();
    }
}
