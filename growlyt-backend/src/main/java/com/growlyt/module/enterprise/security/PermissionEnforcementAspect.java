package com.growlyt.module.enterprise.security;

import com.growlyt.common.exception.ForbiddenException;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.enterprise.entity.CustomRole;
import com.growlyt.module.enterprise.entity.RolePermission;
import com.growlyt.module.enterprise.repository.CustomRoleRepository;
import com.growlyt.module.enterprise.repository.RolePermissionRepository;
import com.growlyt.module.enterprise.service.EnterpriseAuditService;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Aspect for enforcing custom role permissions across the platform.
 * Integrates with enterprise audit logging for denied access.
 */
@Aspect
@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class PermissionEnforcementAspect {

    private final CustomRoleRepository customRoleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final OrganizationMemberRepository memberRepository;
    private final OrganizationRepository organizationRepository;
    private final EnterpriseAuditService auditService;

    // Role hierarchy (higher index = more privileges)
    private static final Map<String, Integer> ROLE_HIERARCHY = Map.of(
            "VIEWER", 0,
            "EDITOR", 1,
            "ADMIN", 2,
            "OWNER", 3
    );

    // Default permissions by role
    private static final Map<String, Set<String>> DEFAULT_ROLE_PERMISSIONS = Map.of(
            "OWNER", Set.of("*"),
            "ADMIN", Set.of(
                    "content.*", "leads.*", "seo.*", "reports.*",
                    "settings.view", "team.view", "team.manage",
                    "integrations.*", "billing.view"
            ),
            "EDITOR", Set.of(
                    "content.view", "content.create", "content.edit", "content.publish",
                    "leads.view", "seo.view", "seo.edit", "reports.view"
            ),
            "VIEWER", Set.of(
                    "content.view", "leads.view", "reports.view"
            )
    );

    @Around("@annotation(requiresPermission)")
    public Object enforcePermission(ProceedingJoinPoint joinPoint,
                                    RequiresPermission requiresPermission) throws Throwable {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            throw new ForbiddenException("Authentication required");
        }

        String userRole = principal.getRole();
        UUID userId = principal.getUserId();
        UUID organizationId = principal.getOrganizationId();

        // Check minimum role requirement
        if (!meetsMinimumRole(userRole, requiresPermission.minRole())) {
            logDeniedAccess(requiresPermission, principal, joinPoint, "Insufficient role level");
            throw new ForbiddenException("Insufficient permissions to access this resource");
        }

        // Owner has all permissions
        if ("OWNER".equals(userRole)) {
            return joinPoint.proceed();
        }

        // Get effective permissions for the user
        Set<String> effectivePermissions = getEffectivePermissions(userId, organizationId, userRole);

        // Check required permissions
        String[] requiredPermissions = requiresPermission.value();
        boolean hasPermission;

        if (requiresPermission.requireAll()) {
            // AND logic - user must have all permissions
            hasPermission = Arrays.stream(requiredPermissions)
                    .allMatch(p -> matchesPermission(effectivePermissions, p));
        } else {
            // OR logic - user must have at least one permission
            hasPermission = Arrays.stream(requiredPermissions)
                    .anyMatch(p -> matchesPermission(effectivePermissions, p));
        }

        if (!hasPermission) {
            logDeniedAccess(requiresPermission, principal, joinPoint,
                    "Missing required permissions: " + Arrays.toString(requiredPermissions));
            throw new ForbiddenException("You do not have permission to perform this action");
        }

        return joinPoint.proceed();
    }

    /**
     * Check if user's role meets minimum required role.
     */
    private boolean meetsMinimumRole(String userRole, String minRole) {
        int userRoleLevel = ROLE_HIERARCHY.getOrDefault(userRole, 0);
        int minRoleLevel = ROLE_HIERARCHY.getOrDefault(minRole, 0);
        return userRoleLevel >= minRoleLevel;
    }

    /**
     * Get effective permissions for a user considering custom roles.
     */
    private Set<String> getEffectivePermissions(UUID userId, UUID organizationId, String baseRole) {
        Set<String> permissions = new HashSet<>();

        // Add default role permissions
        Set<String> defaultPerms = DEFAULT_ROLE_PERMISSIONS.get(baseRole);
        if (defaultPerms != null) {
            permissions.addAll(defaultPerms);
        }

        // Check for custom role
        if (organizationId != null) {
            Optional<OrganizationMember> memberOpt = memberRepository
                    .findByOrganization_IdAndUser_Id(organizationId, userId);

            if (memberOpt.isPresent()) {
                OrganizationMember member = memberOpt.get();

                // If member has a custom role, use its permissions instead
                if (member.getCustomRoleId() != null) {
                    Optional<CustomRole> customRoleOpt = customRoleRepository.findById(member.getCustomRoleId());
                    if (customRoleOpt.isPresent() && customRoleOpt.get().getIsActive()) {
                        CustomRole customRole = customRoleOpt.get();

                        // Start with base role permissions
                        if (customRole.getBaseRole() != null) {
                            Set<String> basePerms = DEFAULT_ROLE_PERMISSIONS.get(customRole.getBaseRole());
                            if (basePerms != null) {
                                permissions.addAll(basePerms);
                            }
                        }

                        // Apply custom permission overrides
                        List<RolePermission> customPermissions = rolePermissionRepository
                                .findByCustomRole_Id(customRole.getId());

                        for (RolePermission rp : customPermissions) {
                            if (rp.getGranted()) {
                                permissions.add(rp.getPermission());
                            } else {
                                permissions.remove(rp.getPermission());
                            }
                        }
                    }
                }
            }
        }

        return permissions;
    }

    /**
     * Check if effective permissions include the required permission.
     * Supports wildcard matching (e.g., "content.*" matches "content.create").
     */
    private boolean matchesPermission(Set<String> effectivePermissions, String required) {
        // Check for global wildcard
        if (effectivePermissions.contains("*")) {
            return true;
        }

        // Direct match
        if (effectivePermissions.contains(required)) {
            return true;
        }

        // Check for category wildcard
        String category = required.contains(".") ? required.substring(0, required.indexOf('.')) : required;
        if (effectivePermissions.contains(category + ".*")) {
            return true;
        }

        return false;
    }

    /**
     * Log denied access attempt for audit trail.
     */
    private void logDeniedAccess(RequiresPermission requiresPermission, UserPrincipal principal,
                                 ProceedingJoinPoint joinPoint, String reason) {
        if (!requiresPermission.auditDenied()) {
            return;
        }

        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            String resource = signature.getDeclaringType().getSimpleName() + "." + method.getName();

            // Get request details
            String ipAddress = null;
            String userAgent = null;
            var attrs = RequestContextHolder.getRequestAttributes();
            if (attrs instanceof ServletRequestAttributes servletAttrs) {
                var request = servletAttrs.getRequest();
                ipAddress = request.getHeader("X-Forwarded-For");
                if (ipAddress == null || ipAddress.isEmpty()) {
                    ipAddress = request.getRemoteAddr();
                }
                userAgent = request.getHeader("User-Agent");
            }

            // Log to enterprise audit
            if (principal.getOrganizationId() != null) {
                Organization org = organizationRepository.findById(principal.getOrganizationId()).orElse(null);
                if (org != null) {
                    auditService.logDeniedAccess(
                            org,
                            principal.getUserId(),
                            principal.getEmail(),
                            resource,
                            Arrays.toString(requiresPermission.value()),
                            reason,
                            ipAddress,
                            userAgent
                    );
                }
            }

            log.warn("Access denied: user={}, resource={}, required={}, reason={}",
                    principal.getEmail(), resource, Arrays.toString(requiresPermission.value()), reason);
        } catch (Exception e) {
            log.error("Failed to log denied access", e);
        }
    }
}
