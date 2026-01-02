package com.growlyt.module.agency.security;

import com.growlyt.module.agency.entity.AgencyAuditLog;
import com.growlyt.module.agency.repository.AgencyAuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Aspect for enforcing data isolation and auditing in agency context.
 */
@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class DataIsolationAspect {

    private final AgencySecurityContext securityContext;
    private final AgencyAuditLogRepository auditLogRepository;

    /**
     * Annotation to mark methods that require agency context.
     */
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface RequiresAgencyContext {
        boolean adminOnly() default false;
        boolean auditAction() default true;
        String actionType() default "";
    }

    /**
     * Annotation to mark methods that should be audited during impersonation.
     */
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface AuditImpersonationAction {
        String actionType();
        String resourceType() default "";
    }

    /**
     * Enforce agency context for methods annotated with @RequiresAgencyContext.
     */
    @Around("@annotation(requiresAgencyContext)")
    public Object enforceAgencyContext(ProceedingJoinPoint joinPoint,
                                        RequiresAgencyContext requiresAgencyContext) throws Throwable {
        // Verify agency access
        if (requiresAgencyContext.adminOnly()) {
            securityContext.requireAgencyAdmin();
        } else {
            securityContext.requireAgencyManager();
        }

        // Get agency for context
        var agency = securityContext.getCurrentAgency();
        log.debug("Agency context established for agency: {}", agency.getId());

        // Execute the method
        Object result = joinPoint.proceed();

        // Audit if required
        if (requiresAgencyContext.auditAction() && !requiresAgencyContext.actionType().isEmpty()) {
            auditAction(requiresAgencyContext.actionType(), joinPoint, result);
        }

        return result;
    }

    /**
     * Audit actions performed during impersonation.
     */
    @Around("@annotation(auditImpersonationAction)")
    public Object auditImpersonation(ProceedingJoinPoint joinPoint,
                                     AuditImpersonationAction auditImpersonationAction) throws Throwable {
        // Check if impersonating
        var impersonationContext = securityContext.getImpersonationContext();

        // Execute the method
        Object result = joinPoint.proceed();

        // If impersonating, create audit log
        if (impersonationContext != null) {
            createImpersonationAuditLog(
                    impersonationContext,
                    auditImpersonationAction.actionType(),
                    auditImpersonationAction.resourceType(),
                    joinPoint,
                    result
            );
        }

        return result;
    }

    /**
     * Create audit log entry for impersonation action.
     */
    private void createImpersonationAuditLog(
            AgencySecurityContext.ImpersonationContext context,
            String actionType,
            String resourceType,
            ProceedingJoinPoint joinPoint,
            Object result) {

        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String methodName = signature.getMethod().getName();

            // Extract resource ID from result if possible
            UUID resourceId = extractResourceId(result);

            // Create audit details
            Map<String, Object> details = new HashMap<>();
            details.put("method", methodName);
            details.put("class", signature.getDeclaringTypeName());
            details.put("impersonationSessionId", context.sessionId().toString());

            AgencyAuditLog auditLog = AgencyAuditLog.builder()
                    .agency(securityContext.getCurrentAgency())
                    .client(securityContext.verifyClientAccess(context.clientId()))
                    .user(securityContext.getCurrentUser())
                    .action(actionType)
                    .resourceType(resourceType.isEmpty() ? extractResourceType(signature) : resourceType)
                    .resourceId(resourceId)
                    .details(details)
                    .ipAddress(getClientIpAddress())
                    .userAgent(getUserAgent())
                    .impersonationContext(Map.of(
                            "sessionId", context.sessionId().toString(),
                            "agencyUserId", context.agencyUserId().toString(),
                            "clientId", context.clientId().toString()
                    ))
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created for impersonation action: {}", actionType);
        } catch (Exception e) {
            // Don't fail the main operation if audit logging fails
            log.error("Failed to create audit log for impersonation action", e);
        }
    }

    /**
     * Audit a regular action.
     */
    private void auditAction(String actionType, ProceedingJoinPoint joinPoint, Object result) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            UUID resourceId = extractResourceId(result);

            Map<String, Object> details = new HashMap<>();
            details.put("method", signature.getMethod().getName());
            details.put("class", signature.getDeclaringTypeName());

            AgencyAuditLog auditLog = AgencyAuditLog.builder()
                    .agency(securityContext.getCurrentAgency())
                    .user(securityContext.getCurrentUser())
                    .action(actionType)
                    .resourceType(extractResourceType(signature))
                    .resourceId(resourceId)
                    .details(details)
                    .ipAddress(getClientIpAddress())
                    .userAgent(getUserAgent())
                    .build();

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to create audit log", e);
        }
    }

    /**
     * Extract resource ID from result object.
     */
    private UUID extractResourceId(Object result) {
        if (result == null) {
            return null;
        }

        try {
            var method = result.getClass().getMethod("getId");
            var id = method.invoke(result);
            if (id instanceof UUID) {
                return (UUID) id;
            } else if (id instanceof String) {
                return UUID.fromString((String) id);
            }
        } catch (Exception e) {
            // Result doesn't have getId method or it failed
        }

        return null;
    }

    /**
     * Extract resource type from method signature.
     */
    private String extractResourceType(MethodSignature signature) {
        String className = signature.getDeclaringType().getSimpleName();
        // Remove "Service" or "Controller" suffix
        return className.replaceAll("(Service|Controller)$", "").toUpperCase();
    }

    /**
     * Get client IP address from request.
     */
    private String getClientIpAddress() {
        try {
            var attrs = org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attrs instanceof org.springframework.web.context.request.ServletRequestAttributes servletAttrs) {
                var request = servletAttrs.getRequest();
                String forwarded = request.getHeader("X-Forwarded-For");
                if (forwarded != null && !forwarded.isEmpty()) {
                    return forwarded.split(",")[0].trim();
                }
                return request.getRemoteAddr();
            }
        } catch (Exception e) {
            log.debug("Could not get client IP address", e);
        }
        return null;
    }

    /**
     * Get user agent from request.
     */
    private String getUserAgent() {
        try {
            var attrs = org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attrs instanceof org.springframework.web.context.request.ServletRequestAttributes servletAttrs) {
                return servletAttrs.getRequest().getHeader("User-Agent");
            }
        } catch (Exception e) {
            log.debug("Could not get user agent", e);
        }
        return null;
    }
}
