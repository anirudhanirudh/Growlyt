package com.growlyt.module.system.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.growlyt.module.system.entity.AuditLog;
import com.growlyt.module.system.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;
import java.util.*;

/**
 * Service for audit logging of entity changes.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    // Fields to mask in audit logs
    private static final Set<String> SENSITIVE_FIELDS = Set.of(
            "password", "passwordHash", "token", "secret", "apiKey",
            "accessToken", "refreshToken", "creditCard", "ssn"
    );

    /**
     * Log entity creation.
     */
    @Async("auditExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logCreate(String entityType, UUID entityId, Object entity) {
        logCreate(entityType, entityId, entity, null);
    }

    /**
     * Log entity creation with actor.
     */
    @Async("auditExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logCreate(String entityType, UUID entityId, Object entity, UUID actorId) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(AuditLog.Action.CREATE)
                    .actorId(actorId)
                    .actorType(actorId != null ? AuditLog.ActorType.USER : AuditLog.ActorType.SYSTEM)
                    .newValue(toMap(entity))
                    .ipAddress(getClientIp())
                    .userAgent(getUserAgent())
                    .createdAt(Instant.now())
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created: {} {} - CREATE", entityType, entityId);
        } catch (Exception e) {
            log.error("Failed to create audit log: {}", e.getMessage(), e);
        }
    }

    /**
     * Log entity update.
     */
    @Async("auditExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logUpdate(String entityType, UUID entityId, Object oldEntity, Object newEntity) {
        logUpdate(entityType, entityId, oldEntity, newEntity, null);
    }

    /**
     * Log entity update with actor.
     */
    @Async("auditExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logUpdate(String entityType, UUID entityId, Object oldEntity, Object newEntity, UUID actorId) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(AuditLog.Action.UPDATE)
                    .actorId(actorId)
                    .actorType(actorId != null ? AuditLog.ActorType.USER : AuditLog.ActorType.SYSTEM)
                    .oldValue(toMap(oldEntity))
                    .newValue(toMap(newEntity))
                    .ipAddress(getClientIp())
                    .userAgent(getUserAgent())
                    .createdAt(Instant.now())
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created: {} {} - UPDATE", entityType, entityId);
        } catch (Exception e) {
            log.error("Failed to create audit log: {}", e.getMessage(), e);
        }
    }

    /**
     * Log entity deletion.
     */
    @Async("auditExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logDelete(String entityType, UUID entityId, Object entity) {
        logDelete(entityType, entityId, entity, null);
    }

    /**
     * Log entity deletion with actor.
     */
    @Async("auditExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logDelete(String entityType, UUID entityId, Object entity, UUID actorId) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(AuditLog.Action.DELETE)
                    .actorId(actorId)
                    .actorType(actorId != null ? AuditLog.ActorType.USER : AuditLog.ActorType.SYSTEM)
                    .oldValue(toMap(entity))
                    .ipAddress(getClientIp())
                    .userAgent(getUserAgent())
                    .createdAt(Instant.now())
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created: {} {} - DELETE", entityType, entityId);
        } catch (Exception e) {
            log.error("Failed to create audit log: {}", e.getMessage(), e);
        }
    }

    /**
     * Log entity access (for sensitive data access tracking).
     */
    @Async("auditExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAccess(String entityType, UUID entityId, String accessType, UUID actorId) {
        try {
            Map<String, Object> accessDetails = new HashMap<>();
            accessDetails.put("accessType", accessType);
            accessDetails.put("timestamp", Instant.now().toString());

            AuditLog auditLog = AuditLog.builder()
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(AuditLog.Action.ACCESS)
                    .actorId(actorId)
                    .actorType(actorId != null ? AuditLog.ActorType.USER : AuditLog.ActorType.SYSTEM)
                    .newValue(accessDetails)
                    .ipAddress(getClientIp())
                    .userAgent(getUserAgent())
                    .createdAt(Instant.now())
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created: {} {} - ACCESS ({})", entityType, entityId, accessType);
        } catch (Exception e) {
            log.error("Failed to create audit log: {}", e.getMessage(), e);
        }
    }

    /**
     * Log an action with organization context (commonly used by services).
     */
    @Async("auditExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAction(String action, UUID organizationId, Map<String, String> details) {
        try {
            Map<String, Object> detailsMap = details != null ? new HashMap<>(details) : new HashMap<>();
            detailsMap.put("organizationId", organizationId.toString());

            AuditLog auditLog = AuditLog.builder()
                    .entityType("ACTION")
                    .entityId(organizationId)
                    .action(action)
                    .actorType(AuditLog.ActorType.SYSTEM)
                    .newValue(detailsMap)
                    .ipAddress(getClientIp())
                    .userAgent(getUserAgent())
                    .createdAt(Instant.now())
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created: ACTION {} - {}", organizationId, action);
        } catch (Exception e) {
            log.error("Failed to create audit log: {}", e.getMessage(), e);
        }
    }

    /**
     * Log a simple action with details (commonly used by services).
     */
    @Async("auditExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String action, String entityType, UUID entityId, Map<String, String> details) {
        try {
            Map<String, Object> detailsMap = details != null ? new HashMap<>(details) : new HashMap<>();

            AuditLog auditLog = AuditLog.builder()
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(action)
                    .actorType(AuditLog.ActorType.SYSTEM)
                    .newValue(detailsMap)
                    .ipAddress(getClientIp())
                    .userAgent(getUserAgent())
                    .createdAt(Instant.now())
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created: {} {} - {}", entityType, entityId, action);
        } catch (Exception e) {
            log.error("Failed to create audit log: {}", e.getMessage(), e);
        }
    }

    /**
     * Log a custom action asynchronously.
     */
    @Async("auditExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAsync(String entityType, UUID entityId, String action, Object oldValue, Object newValue) {
        logAsync(entityType, entityId, action, oldValue, newValue, null);
    }

    /**
     * Log a custom action asynchronously with actor.
     */
    @Async("auditExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAsync(String entityType, UUID entityId, String action, Object oldValue, Object newValue, UUID actorId) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(action)
                    .actorId(actorId)
                    .actorType(actorId != null ? AuditLog.ActorType.USER : AuditLog.ActorType.SYSTEM)
                    .oldValue(toMap(oldValue))
                    .newValue(toMap(newValue))
                    .ipAddress(getClientIp())
                    .userAgent(getUserAgent())
                    .createdAt(Instant.now())
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created: {} {} - {}", entityType, entityId, action);
        } catch (Exception e) {
            log.error("Failed to create audit log: {}", e.getMessage(), e);
        }
    }

    /**
     * Get audit history for an entity.
     */
    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditHistory(String entityType, UUID entityId, Pageable pageable) {
        return auditLogRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
                entityType, entityId, pageable);
    }

    /**
     * Get recent audit logs for an entity.
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getRecentAuditLogs(String entityType, UUID entityId) {
        return auditLogRepository.findTop10ByEntityTypeAndEntityIdOrderByCreatedAtDesc(
                entityType, entityId);
    }

    /**
     * Get audit logs by actor.
     */
    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogsByActor(UUID actorId, Pageable pageable) {
        return auditLogRepository.findByActorIdOrderByCreatedAtDesc(actorId, pageable);
    }

    /**
     * Convert entity to map for storage, masking sensitive fields.
     */
    private Map<String, Object> toMap(Object entity) {
        if (entity == null) {
            return null;
        }

        try {
            Map<String, Object> map = objectMapper.convertValue(entity,
                    new TypeReference<Map<String, Object>>() {});
            return maskSensitiveFields(map);
        } catch (Exception e) {
            log.warn("Failed to convert entity to map: {}", e.getMessage());
            return Map.of("_error", "Failed to serialize entity");
        }
    }

    /**
     * Mask sensitive fields in the map.
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> maskSensitiveFields(Map<String, Object> map) {
        Map<String, Object> result = new HashMap<>();

        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            if (isSensitiveField(key)) {
                result.put(key, "***MASKED***");
            } else if (value instanceof Map) {
                result.put(key, maskSensitiveFields((Map<String, Object>) value));
            } else if (value instanceof List) {
                result.put(key, maskSensitiveList((List<?>) value));
            } else {
                result.put(key, value);
            }
        }

        return result;
    }

    @SuppressWarnings("unchecked")
    private List<?> maskSensitiveList(List<?> list) {
        List<Object> result = new ArrayList<>();
        for (Object item : list) {
            if (item instanceof Map) {
                result.add(maskSensitiveFields((Map<String, Object>) item));
            } else {
                result.add(item);
            }
        }
        return result;
    }

    private boolean isSensitiveField(String fieldName) {
        String lowerField = fieldName.toLowerCase();
        return SENSITIVE_FIELDS.stream().anyMatch(lowerField::contains);
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty()) {
                    ip = request.getHeader("X-Real-IP");
                }
                if (ip == null || ip.isEmpty()) {
                    ip = request.getRemoteAddr();
                }
                return ip;
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }

    private String getUserAgent() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                return request.getHeader("User-Agent");
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }
}
