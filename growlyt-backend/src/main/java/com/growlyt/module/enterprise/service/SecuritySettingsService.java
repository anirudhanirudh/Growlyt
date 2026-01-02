package com.growlyt.module.enterprise.service;

import com.growlyt.common.exception.*;
import com.growlyt.module.enterprise.dto.*;
import com.growlyt.module.enterprise.entity.SecuritySettings;
import com.growlyt.module.enterprise.entity.SessionLog;
import com.growlyt.module.enterprise.repository.SecuritySettingsRepository;
import com.growlyt.module.enterprise.repository.SessionLogRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for security settings management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SecuritySettingsService {

    private final SecuritySettingsRepository securitySettingsRepository;
    private final SessionLogRepository sessionLogRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final EnterpriseAuditService auditService;

    /**
     * Get security settings for organization.
     */
    @Transactional(readOnly = true)
    public SecuritySettingsResponse getSecuritySettings(UUID organizationId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, "settings.view");

        SecuritySettings settings = securitySettingsRepository.findByOrganization_Id(organizationId)
                .orElseGet(() -> createDefaultSettings(organizationId));

        return mapToSecuritySettingsResponse(settings);
    }

    /**
     * Update security settings.
     */
    @Transactional
    public SecuritySettingsResponse updateSecuritySettings(UUID organizationId, SecuritySettingsRequest request, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "settings.edit");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        SecuritySettings settings = securitySettingsRepository.findByOrganization_Id(organizationId)
                .orElseGet(() -> {
                    SecuritySettings newSettings = SecuritySettings.builder()
                            .organization(org)
                            .build();
                    return securitySettingsRepository.save(newSettings);
                });

        // Update fields if provided
        if (request.getMfaRequired() != null) {
            settings.setMfaRequired(request.getMfaRequired());
        }
        if (request.getMfaMethods() != null) {
            settings.setMfaMethods(request.getMfaMethods());
        }
        if (request.getPasswordMinLength() != null) {
            settings.setPasswordMinLength(request.getPasswordMinLength());
        }
        if (request.getPasswordRequireUppercase() != null) {
            settings.setPasswordRequireUppercase(request.getPasswordRequireUppercase());
        }
        if (request.getPasswordRequireLowercase() != null) {
            settings.setPasswordRequireLowercase(request.getPasswordRequireLowercase());
        }
        if (request.getPasswordRequireNumber() != null) {
            settings.setPasswordRequireNumber(request.getPasswordRequireNumber());
        }
        if (request.getPasswordRequireSpecial() != null) {
            settings.setPasswordRequireSpecial(request.getPasswordRequireSpecial());
        }
        if (request.getPasswordExpiryDays() != null) {
            settings.setPasswordExpiryDays(request.getPasswordExpiryDays() == 0 ? null : request.getPasswordExpiryDays());
        }
        if (request.getSessionTimeoutMinutes() != null) {
            settings.setSessionTimeoutMinutes(request.getSessionTimeoutMinutes());
        }
        if (request.getMaxConcurrentSessions() != null) {
            settings.setMaxConcurrentSessions(request.getMaxConcurrentSessions());
        }
        if (request.getIpWhitelistEnabled() != null) {
            settings.setIpWhitelistEnabled(request.getIpWhitelistEnabled());
        }
        if (request.getIpWhitelist() != null) {
            settings.setIpWhitelist(request.getIpWhitelist());
        }
        if (request.getLoginAttemptLimit() != null) {
            settings.setLoginAttemptLimit(request.getLoginAttemptLimit());
        }
        if (request.getLoginLockoutMinutes() != null) {
            settings.setLoginLockoutMinutes(request.getLoginLockoutMinutes());
        }

        settings = securitySettingsRepository.save(settings);

        auditService.logAction(org, user, "security.update", "SecuritySettings", settings.getId(),
                "Security Settings", null);

        log.info("Security settings updated for organization {}", organizationId);

        return mapToSecuritySettingsResponse(settings);
    }

    /**
     * Get active sessions for user.
     */
    @Transactional(readOnly = true)
    public List<SessionResponse> getUserSessions(UUID organizationId, UUID targetUserId, UUID actorId) {
        getOrganizationWithPermission(organizationId, actorId, "settings.view");

        // Can view own sessions or need team.view permission for others
        if (!targetUserId.equals(actorId)) {
            OrganizationMember member = memberRepository.findByOrganization_IdAndUser_Id(organizationId, actorId)
                    .orElseThrow(() -> new ForbiddenException("You are not a member of this organization"));
            if (!member.hasPermission("team.view") && !member.hasPermission("*")) {
                throw new ForbiddenException("You do not have permission to view other users' sessions");
            }
        }

        List<SessionLog> sessions = sessionLogRepository.findByUser_IdAndIsCurrentTrue(targetUserId);

        return sessions.stream()
                .map(this::mapToSessionResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all sessions for organization.
     */
    @Transactional(readOnly = true)
    public Page<SessionResponse> getOrganizationSessions(UUID organizationId, UUID userId, Pageable pageable) {
        getOrganizationWithPermission(organizationId, userId, "settings.view");

        Page<SessionLog> sessions = sessionLogRepository.findByOrganization_IdOrderByStartedAtDesc(
                organizationId, pageable);

        return sessions.map(this::mapToSessionResponse);
    }

    /**
     * Terminate a specific session.
     */
    @Transactional
    public void terminateSession(UUID organizationId, String sessionId, UUID actorId) {
        Organization org = getOrganizationWithPermission(organizationId, actorId, "settings.edit");
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", actorId));

        SessionLog session = sessionLogRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", "sessionId", sessionId));

        if (!session.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Session does not belong to this organization");
        }

        session.terminate("forced");
        sessionLogRepository.save(session);

        auditService.logAction(org, actor, "session.terminate", "Session", session.getId(),
                session.getUser().getEmail(), Map.of("sessionId", sessionId));

        log.info("Session {} terminated by {}", sessionId, actorId);
    }

    /**
     * Terminate all sessions for a user except current.
     */
    @Transactional
    public int terminateAllSessions(UUID organizationId, UUID targetUserId, UUID actorId, String currentSessionId) {
        Organization org = getOrganizationWithPermission(organizationId, actorId, "settings.edit");
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", actorId));

        // Verify target user is in organization
        if (!memberRepository.existsByOrganization_IdAndUser_Id(organizationId, targetUserId)) {
            throw new ForbiddenException("User is not a member of this organization");
        }

        List<SessionLog> sessions = sessionLogRepository.findByUser_IdAndIsCurrentTrue(targetUserId);
        int terminated = 0;

        for (SessionLog session : sessions) {
            if (currentSessionId != null && session.getSessionId().equals(currentSessionId)) {
                continue; // Skip current session
            }
            session.terminate("forced");
            sessionLogRepository.save(session);
            terminated++;
        }

        if (terminated > 0) {
            User targetUser = userRepository.findById(targetUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", targetUserId));
            auditService.logAction(org, actor, "session.terminate_all", "User", targetUserId,
                    targetUser.getEmail(), Map.of("count", terminated));
        }

        log.info("{} sessions terminated for user {} by {}", terminated, targetUserId, actorId);

        return terminated;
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

    private SecuritySettings createDefaultSettings(UUID organizationId) {
        return SecuritySettings.builder()
                .mfaRequired(false)
                .mfaMethods(List.of("totp", "sms"))
                .passwordMinLength(8)
                .passwordRequireUppercase(true)
                .passwordRequireLowercase(true)
                .passwordRequireNumber(true)
                .passwordRequireSpecial(false)
                .sessionTimeoutMinutes(480)
                .maxConcurrentSessions(5)
                .ipWhitelistEnabled(false)
                .ipWhitelist(List.of())
                .loginAttemptLimit(5)
                .loginLockoutMinutes(30)
                .requireEmailVerification(true)
                .allowedAuthMethods(List.of("password", "sso", "magic_link"))
                .build();
    }

    private SecuritySettingsResponse mapToSecuritySettingsResponse(SecuritySettings settings) {
        List<String> warnings = new ArrayList<>();

        if (!settings.getMfaRequired()) {
            warnings.add("MFA is not required for all users");
        }
        if (settings.getPasswordMinLength() < 12) {
            warnings.add("Consider increasing minimum password length to 12 characters");
        }
        if (!settings.getPasswordRequireSpecial()) {
            warnings.add("Consider requiring special characters in passwords");
        }

        return SecuritySettingsResponse.builder()
                .mfaRequired(settings.getMfaRequired())
                .mfaMethods(settings.getMfaMethods())
                .passwordMinLength(settings.getPasswordMinLength())
                .passwordRequireUppercase(settings.getPasswordRequireUppercase())
                .passwordRequireLowercase(settings.getPasswordRequireLowercase())
                .passwordRequireNumber(settings.getPasswordRequireNumber())
                .passwordRequireSpecial(settings.getPasswordRequireSpecial())
                .passwordExpiryDays(settings.getPasswordExpiryDays())
                .passwordRequirements(settings.getPasswordRequirements())
                .sessionTimeoutMinutes(settings.getSessionTimeoutMinutes())
                .maxConcurrentSessions(settings.getMaxConcurrentSessions())
                .ipWhitelistEnabled(settings.getIpWhitelistEnabled())
                .ipWhitelist(settings.getIpWhitelist())
                .apiIpWhitelistEnabled(settings.getApiIpWhitelistEnabled())
                .apiIpWhitelist(settings.getApiIpWhitelist())
                .loginAttemptLimit(settings.getLoginAttemptLimit())
                .loginLockoutMinutes(settings.getLoginLockoutMinutes())
                .requireEmailVerification(settings.getRequireEmailVerification())
                .allowedAuthMethods(settings.getAllowedAuthMethods())
                .updatedAt(settings.getUpdatedAt())
                .warnings(warnings)
                .build();
    }

    private SessionResponse mapToSessionResponse(SessionLog session) {
        return SessionResponse.builder()
                .id(session.getId())
                .sessionId(session.getSessionId())
                .deviceType(session.getDeviceType())
                .browser(session.getBrowser())
                .os(session.getOs())
                .ipAddress(session.getIpAddress())
                .location(session.getLocation())
                .authMethod(session.getAuthMethod())
                .isCurrent(session.getIsCurrent())
                .startedAt(session.getStartedAt())
                .durationMinutes(session.getDurationMinutes())
                .build();
    }
}
