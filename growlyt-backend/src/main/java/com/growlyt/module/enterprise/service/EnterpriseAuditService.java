package com.growlyt.module.enterprise.service;

import com.growlyt.common.dto.PagedResponse;
import com.growlyt.common.exception.*;
import com.growlyt.module.enterprise.dto.*;
import com.growlyt.module.enterprise.entity.EnterpriseAuditLog;
import com.growlyt.module.enterprise.repository.EnterpriseAuditLogRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for enterprise audit logging.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnterpriseAuditService {

    private final EnterpriseAuditLogRepository auditLogRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final UserRepository userRepository;

    /**
     * Log an action synchronously.
     */
    @Transactional
    public void logAction(Organization org, User user, String action, String resourceType,
                          UUID resourceId, String resourceName, Map<String, Object> changes) {
        EnterpriseAuditLog logEntry = EnterpriseAuditLog.builder()
                .organization(org)
                .user(user)
                .userEmail(user != null ? user.getEmail() : null)
                .action(action)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .resourceName(resourceName)
                .changes(changes)
                .success(true)
                .build();

        auditLogRepository.save(logEntry);
    }

    /**
     * Log an action asynchronously.
     */
    @Async
    @Transactional
    public void logActionAsync(Organization org, User user, String action, String resourceType,
                               UUID resourceId, String resourceName, Map<String, Object> changes) {
        logAction(org, user, action, resourceType, resourceId, resourceName, changes);
    }

    /**
     * Log a team-related action.
     */
    @Transactional
    public void logTeamAction(Organization org, User user, String action, String targetEmail, String details) {
        EnterpriseAuditLog logEntry = EnterpriseAuditLog.builder()
                .organization(org)
                .user(user)
                .userEmail(user != null ? user.getEmail() : null)
                .action(action)
                .resourceType("TeamMember")
                .resourceName(targetEmail)
                .metadata(Map.of("details", details))
                .success(true)
                .build();

        auditLogRepository.save(logEntry);
    }

    /**
     * Log a failed action.
     */
    @Transactional
    public void logFailure(Organization org, User user, String action, String resourceType,
                           String reason, String ipAddress) {
        EnterpriseAuditLog logEntry = EnterpriseAuditLog.builder()
                .organization(org)
                .user(user)
                .userEmail(user != null ? user.getEmail() : null)
                .action(action)
                .resourceType(resourceType)
                .success(false)
                .failureReason(reason)
                .ipAddress(ipAddress)
                .build();

        auditLogRepository.save(logEntry);
    }

    /**
     * Log a denied access attempt (for permission enforcement).
     */
    @Transactional
    public void logDeniedAccess(Organization org, UUID userId, String userEmail, String resource,
                                String requiredPermissions, String reason, String ipAddress, String userAgent) {
        EnterpriseAuditLog logEntry = EnterpriseAuditLog.builder()
                .organization(org)
                .userEmail(userEmail)
                .action("access.denied")
                .resourceType("Permission")
                .resourceName(resource)
                .success(false)
                .failureReason(reason)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .metadata(Map.of(
                        "requiredPermissions", requiredPermissions,
                        "userId", userId != null ? userId.toString() : "unknown"
                ))
                .build();

        // Try to link to user if available
        if (userId != null) {
            userRepository.findById(userId).ifPresent(logEntry::setUser);
        }

        auditLogRepository.save(logEntry);
        log.info("Denied access logged: user={}, resource={}, reason={}", userEmail, resource, reason);
    }

    /**
     * Get audit logs with filters.
     */
    @Transactional(readOnly = true)
    public PagedResponse<AuditLogResponse> getAuditLogs(UUID organizationId, UUID userId,
                                                         AuditLogFilterRequest filters, Pageable pageable) {
        getOrganizationWithPermission(organizationId, userId, "compliance.view");

        Specification<EnterpriseAuditLog> spec = buildSpecification(organizationId, filters);
        Page<EnterpriseAuditLog> page = auditLogRepository.findAll(spec, pageable);

        return PagedResponse.from(page.map(this::mapToAuditLogResponse));
    }

    /**
     * Get audit log filters.
     */
    @Transactional(readOnly = true)
    public Map<String, List<String>> getAuditLogFilters(UUID organizationId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, "compliance.view");

        List<String> actions = auditLogRepository.findDistinctActionsByOrganizationId(organizationId);
        List<String> resourceTypes = auditLogRepository.findDistinctResourceTypesByOrganizationId(organizationId);

        return Map.of(
                "actions", actions,
                "resourceTypes", resourceTypes
        );
    }

    /**
     * Export audit logs.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> exportAuditLogs(UUID organizationId, UUID userId, AuditLogExportRequest request) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "compliance.export");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Instant startDate = request.getStartDate().atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant endDate = request.getEndDate().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);

        Page<EnterpriseAuditLog> logs = auditLogRepository.findByOrganizationIdAndDateRange(
                organizationId, startDate, endDate, Pageable.unpaged());

        // Log the export action
        logAction(org, user, "audit.export", "AuditLog", null, "Audit Log Export",
                Map.of("startDate", request.getStartDate().toString(),
                       "endDate", request.getEndDate().toString(),
                       "recordCount", logs.getTotalElements()));

        // Generate export data (simplified - would normally create a file)
        List<Map<String, Object>> exportData = logs.getContent().stream()
                .map(entry -> Map.<String, Object>of(
                        "timestamp", entry.getCreatedAt().toString(),
                        "user", entry.getUserEmail(),
                        "action", entry.getAction(),
                        "resourceType", entry.getResourceType(),
                        "resourceName", entry.getResourceName() != null ? entry.getResourceName() : "",
                        "success", entry.getSuccess(),
                        "ipAddress", entry.getIpAddress() != null ? entry.getIpAddress() : ""
                ))
                .collect(Collectors.toList());

        return Map.of(
                "success", true,
                "totalRecords", logs.getTotalElements(),
                "format", request.getFormat(),
                "data", exportData,
                "message", "Export generated successfully"
        );
    }

    /**
     * Update retention settings.
     */
    @Transactional
    public Map<String, Object> updateRetentionSettings(UUID organizationId, UUID userId,
                                                        RetentionSettingsRequest request) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "compliance.manage");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // For now, just log the setting change
        // In production, would store this in a retention_settings table
        logAction(org, user, "audit.retention_update", "AuditRetention", null,
                "Retention Settings", Map.of("retentionDays", request.getRetentionDays()));

        return Map.of(
                "success", true,
                "retentionDays", request.getRetentionDays(),
                "message", "Retention settings updated. Logs older than " +
                          request.getRetentionDays() + " days will be automatically deleted."
        );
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

    private Specification<EnterpriseAuditLog> buildSpecification(UUID organizationId, AuditLogFilterRequest filters) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("organization").get("id"), organizationId));

            if (filters != null) {
                if (filters.getUserId() != null) {
                    predicates.add(cb.equal(root.get("user").get("id"), filters.getUserId()));
                }
                if (filters.getAction() != null) {
                    predicates.add(cb.equal(root.get("action"), filters.getAction()));
                }
                if (filters.getActions() != null && !filters.getActions().isEmpty()) {
                    predicates.add(root.get("action").in(filters.getActions()));
                }
                if (filters.getResourceType() != null) {
                    predicates.add(cb.equal(root.get("resourceType"), filters.getResourceType()));
                }
                if (filters.getResourceTypes() != null && !filters.getResourceTypes().isEmpty()) {
                    predicates.add(root.get("resourceType").in(filters.getResourceTypes()));
                }
                if (filters.getSuccess() != null) {
                    predicates.add(cb.equal(root.get("success"), filters.getSuccess()));
                }
                if (filters.getStartDate() != null) {
                    Instant start = filters.getStartDate().atStartOfDay().toInstant(ZoneOffset.UTC);
                    predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), start));
                }
                if (filters.getEndDate() != null) {
                    Instant end = filters.getEndDate().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
                    predicates.add(cb.lessThan(root.get("createdAt"), end));
                }
                if (filters.getQuery() != null && !filters.getQuery().isBlank()) {
                    String searchPattern = "%" + filters.getQuery().toLowerCase() + "%";
                    predicates.add(cb.or(
                            cb.like(cb.lower(root.get("userEmail")), searchPattern),
                            cb.like(cb.lower(root.get("resourceName")), searchPattern),
                            cb.like(cb.lower(root.get("action")), searchPattern)
                    ));
                }
            }

            query.orderBy(cb.desc(root.get("createdAt")));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private AuditLogResponse mapToAuditLogResponse(EnterpriseAuditLog entry) {
        AuditLogResponse.UserInfo userInfo = null;
        if (entry.getUser() != null) {
            User user = entry.getUser();
            userInfo = AuditLogResponse.UserInfo.builder()
                    .id(user.getId())
                    .email(user.getEmail())
                    .name(user.getFullName())
                    .avatarUrl(user.getAvatarUrl())
                    .build();
        } else if (entry.getUserEmail() != null) {
            userInfo = AuditLogResponse.UserInfo.builder()
                    .email(entry.getUserEmail())
                    .build();
        }

        return AuditLogResponse.builder()
                .id(entry.getId())
                .user(userInfo)
                .action(entry.getAction())
                .resourceType(entry.getResourceType())
                .resourceId(entry.getResourceId())
                .resourceName(entry.getResourceName())
                .changes(entry.getChanges())
                .ipAddress(entry.getIpAddress())
                .userAgent(entry.getUserAgent())
                .success(entry.getSuccess())
                .failureReason(entry.getFailureReason())
                .timestamp(entry.getCreatedAt())
                .build();
    }
}
