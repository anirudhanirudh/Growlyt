package com.growlyt.module.auth.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Authorization service for SpEL expressions in @PreAuthorize annotations.
 * Used as: @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'PERMISSION_NAME')")
 */
@Component("authz")
@RequiredArgsConstructor
@Slf4j
public class AuthorizationService {

    /**
     * Check if the current authenticated user has access to the specified organization
     * with the required permission.
     *
     * @param organizationId The organization ID to check access for
     * @param permission     The required permission (e.g., 'WEBSITE_READ', 'EXTERNAL_WRITE')
     * @return true if user has access, false otherwise
     */
    public boolean hasOrgAccess(UUID organizationId, String permission) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            log.debug("No authentication found");
            return false;
        }

        if (!(auth.getPrincipal() instanceof UserPrincipal principal)) {
            log.debug("Principal is not UserPrincipal: {}", auth.getPrincipal().getClass());
            return false;
        }

        // Check organization membership
        if (!isUserInOrganization(principal, organizationId)) {
            log.debug("User {} not in organization {}", principal.getEmail(), organizationId);
            return false;
        }

        // Check permission
        if (!hasPermission(principal, permission)) {
            log.debug("User {} does not have permission {}", principal.getEmail(), permission);
            return false;
        }

        return true;
    }

    /**
     * Check if user has access to organization (simple membership check).
     */
    public boolean hasOrgAccess(UUID organizationId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }

        if (!(auth.getPrincipal() instanceof UserPrincipal principal)) {
            return false;
        }

        return isUserInOrganization(principal, organizationId);
    }

    /**
     * Check if user is a member of the specified organization.
     */
    private boolean isUserInOrganization(UserPrincipal principal, UUID organizationId) {
        if (organizationId == null) {
            return false;
        }

        UUID userOrgId = principal.getOrganizationId();
        if (userOrgId == null) {
            return false;
        }

        return userOrgId.equals(organizationId);
    }

    /**
     * Check if user has the required permission.
     * Supports wildcards and role-based permissions.
     */
    private boolean hasPermission(UserPrincipal principal, String permission) {
        if (permission == null || permission.isBlank()) {
            return true; // No permission required
        }

        // Owners have all permissions
        if (principal.isOwner()) {
            return true;
        }

        // Admins have most permissions (except billing management)
        if (principal.isAdmin()) {
            // Admin can do everything except specific owner-only actions
            if (!permission.endsWith("_ADMIN") && !permission.contains("BILLING_MANAGE")) {
                return true;
            }
        }

        // Use the UserPrincipal's built-in permission check
        if (principal.hasPermission(permission)) {
            return true;
        }

        // Check for category wildcard (e.g., WEBSITE_READ matches WEBSITE_*)
        String category = permission.contains("_") ? permission.substring(0, permission.indexOf('_')) : permission;
        if (principal.hasPermission(category + "_*")) {
            return true;
        }

        // Check for global wildcard
        if (principal.hasPermission("*")) {
            return true;
        }

        return false;
    }

    /**
     * Check if current user is the owner of the organization.
     */
    public boolean isOrgOwner(UUID organizationId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }

        if (!(auth.getPrincipal() instanceof UserPrincipal principal)) {
            return false;
        }

        return isUserInOrganization(principal, organizationId) && principal.isOwner();
    }

    /**
     * Check if current user is an admin of the organization.
     */
    public boolean isOrgAdmin(UUID organizationId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }

        if (!(auth.getPrincipal() instanceof UserPrincipal principal)) {
            return false;
        }

        return isUserInOrganization(principal, organizationId) && principal.isAdmin();
    }
}
