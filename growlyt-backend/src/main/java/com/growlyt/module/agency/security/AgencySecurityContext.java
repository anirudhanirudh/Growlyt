package com.growlyt.module.agency.security;

import com.growlyt.module.agency.entity.Agency;
import com.growlyt.module.agency.entity.AgencyClient;
import com.growlyt.module.agency.entity.ImpersonationSession;
import com.growlyt.module.agency.repository.AgencyClientRepository;
import com.growlyt.module.agency.repository.AgencyRepository;
import com.growlyt.module.agency.repository.ImpersonationSessionRepository;
import com.growlyt.module.auth.security.TokenHashingService;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Security context for agency operations.
 * Handles impersonation context, data isolation, and permission checks.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AgencySecurityContext {

    private static final String IMPERSONATION_HEADER = "X-Impersonation-Token";
    private static final String IMPERSONATION_SESSION_ATTR = "impersonation_session";
    private static final String EFFECTIVE_ORG_ATTR = "effective_organization";

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final AgencyRepository agencyRepository;
    private final AgencyClientRepository agencyClientRepository;
    private final ImpersonationSessionRepository impersonationSessionRepository;
    private final TokenHashingService tokenHashingService;

    /**
     * Get the current user principal from security context.
     */
    public UserPrincipal getCurrentPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal)) {
            throw new AccessDeniedException("Not authenticated");
        }
        return (UserPrincipal) auth.getPrincipal();
    }

    /**
     * Get the current user entity from database.
     */
    public User getCurrentUser() {
        UUID userId = getCurrentPrincipal().getUserId();
        return userRepository.findById(userId)
                .orElseThrow(() -> new AccessDeniedException("User not found"));
    }

    /**
     * Get the current user's actual organization (not impersonated).
     */
    public Organization getActualOrganization() {
        UUID orgId = getCurrentPrincipal().getOrganizationId();
        return organizationRepository.findById(orgId)
                .orElseThrow(() -> new AccessDeniedException("Organization not found"));
    }

    /**
     * Get the effective organization - either the impersonated client's org or the actual org.
     */
    public Organization getEffectiveOrganization() {
        ImpersonationSession session = getActiveImpersonationSession();
        if (session != null) {
            return session.getClient().getClientOrganization();
        }
        return getActualOrganization();
    }

    /**
     * Get the effective organization ID for data queries.
     */
    public UUID getEffectiveOrganizationId() {
        return getEffectiveOrganization().getId();
    }

    /**
     * Check if the current request is in impersonation mode.
     */
    public boolean isImpersonating() {
        return getActiveImpersonationSession() != null;
    }

    /**
     * Get the active impersonation session, if any.
     */
    public ImpersonationSession getActiveImpersonationSession() {
        // Check request attribute cache first
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            Object cached = attrs.getAttribute(IMPERSONATION_SESSION_ATTR, RequestAttributes.SCOPE_REQUEST);
            if (cached instanceof ImpersonationSession) {
                return (ImpersonationSession) cached;
            }
        }

        // Look for impersonation token in request header
        String token = getImpersonationToken();
        if (token == null) {
            return null;
        }

        // Hash the token and look up the session
        String tokenHash = tokenHashingService.hashToken(token);
        Optional<ImpersonationSession> sessionOpt = impersonationSessionRepository
                .findBySessionTokenHashWithDetails(tokenHash);

        if (sessionOpt.isEmpty()) {
            return null;
        }

        ImpersonationSession session = sessionOpt.get();

        // Check if session is expired or ended
        if (!session.isActive()) {
            log.warn("Impersonation session expired or ended: {}", session.getId());
            return null;
        }

        // Cache in request attributes
        if (attrs != null) {
            attrs.setAttribute(IMPERSONATION_SESSION_ATTR, session, RequestAttributes.SCOPE_REQUEST);
        }

        return session;
    }

    /**
     * Get the impersonation token from request header.
     */
    private String getImpersonationToken() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes) {
            HttpServletRequest request = ((ServletRequestAttributes) attrs).getRequest();
            return request.getHeader(IMPERSONATION_HEADER);
        }
        return null;
    }

    /**
     * Get the current agency for agency users.
     */
    public Agency getCurrentAgency() {
        UUID orgId = getCurrentPrincipal().getOrganizationId();
        return agencyRepository.findByOrganizationId(orgId)
                .orElseThrow(() -> new AccessDeniedException("User is not associated with an agency"));
    }

    /**
     * Verify the current user has access to a specific client.
     */
    public AgencyClient verifyClientAccess(UUID clientId) {
        Agency agency = getCurrentAgency();
        AgencyClient client = agencyClientRepository.findById(clientId)
                .orElseThrow(() -> new AccessDeniedException("Client not found"));

        if (!client.getAgency().getId().equals(agency.getId())) {
            log.warn("Access denied: User from agency {} tried to access client {} belonging to agency {}",
                    agency.getId(), clientId, client.getAgency().getId());
            throw new AccessDeniedException("Access denied to client");
        }

        return client;
    }

    /**
     * Verify the current user has access to a specific organization.
     */
    public void verifyOrganizationAccess(UUID organizationId) {
        Organization effectiveOrg = getEffectiveOrganization();
        if (!effectiveOrg.getId().equals(organizationId)) {
            throw new AccessDeniedException("Access denied to organization");
        }
    }

    /**
     * Check if the user has agency admin role.
     */
    public boolean isAgencyAdmin() {
        UserPrincipal principal = getCurrentPrincipal();
        String role = principal.getRole();
        return "AGENCY_ADMIN".equals(role) || "OWNER".equals(role);
    }

    /**
     * Check if the user has agency manager role.
     */
    public boolean isAgencyManager() {
        UserPrincipal principal = getCurrentPrincipal();
        String role = principal.getRole();
        return "AGENCY_MANAGER".equals(role) || "AGENCY_ADMIN".equals(role) || "OWNER".equals(role);
    }

    /**
     * Require agency admin role.
     */
    public void requireAgencyAdmin() {
        if (!isAgencyAdmin()) {
            throw new AccessDeniedException("Agency admin role required");
        }
    }

    /**
     * Require agency manager or admin role.
     */
    public void requireAgencyManager() {
        if (!isAgencyManager()) {
            throw new AccessDeniedException("Agency manager role required");
        }
    }

    /**
     * Get the impersonation context for audit logging.
     */
    public ImpersonationContext getImpersonationContext() {
        ImpersonationSession session = getActiveImpersonationSession();
        if (session == null) {
            return null;
        }

        return new ImpersonationContext(
                session.getId(),
                session.getAgencyUser().getId(),
                session.getAgencyUser().getFullName(),
                session.getClient().getId(),
                session.getClient().getClientName()
        );
    }

    /**
     * Record for impersonation context information.
     */
    public record ImpersonationContext(
            UUID sessionId,
            UUID agencyUserId,
            String agencyUserName,
            UUID clientId,
            String clientName
    ) {}
}
