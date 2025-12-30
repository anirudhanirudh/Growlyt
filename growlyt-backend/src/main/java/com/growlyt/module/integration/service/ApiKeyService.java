package com.growlyt.module.integration.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ForbiddenException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.integration.dto.*;
import com.growlyt.module.integration.entity.ApiKey;
import com.growlyt.module.integration.entity.ApiUsage;
import com.growlyt.module.integration.repository.ApiKeyRepository;
import com.growlyt.module.integration.repository.ApiUsageRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing API keys.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final ApiUsageRepository apiUsageRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final SecureRandom secureRandom = new SecureRandom();

    private static final String LIVE_PREFIX = "gly_live_";
    private static final String TEST_PREFIX = "gly_test_";
    private static final int KEY_LENGTH = 32;

    /**
     * List API keys for an organization.
     */
    @Transactional(readOnly = true)
    public Page<ApiKeyResponse> listApiKeys(UUID organizationId, UUID userId, Pageable pageable) {
        validateAccess(organizationId, userId, "api_keys:view");

        return apiKeyRepository.findByOrganization_IdOrderByCreatedAtDesc(organizationId, pageable)
                .map(this::toResponse);
    }

    /**
     * Get API key by ID.
     */
    @Transactional(readOnly = true)
    public ApiKeyResponse getApiKey(UUID apiKeyId, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "api_keys:view");

        ApiKey apiKey = apiKeyRepository.findById(apiKeyId)
                .orElseThrow(() -> new ResourceNotFoundException("ApiKey", "id", apiKeyId));

        if (!apiKey.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("API key does not belong to organization");
        }

        return toResponse(apiKey);
    }

    /**
     * Create a new API key.
     */
    @Transactional
    public ApiKeyResponse createApiKey(UUID organizationId, CreateApiKeyRequest request, UUID userId) {
        validateAccess(organizationId, userId, "api_keys:manage");

        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Check for duplicate name
        if (apiKeyRepository.existsByOrganization_IdAndName(organizationId, request.getName())) {
            throw new BusinessException("DUPLICATE_NAME", "An API key with this name already exists");
        }

        // Check API key limit (e.g., 10 per organization)
        long activeKeys = apiKeyRepository.countActiveByOrganizationId(organizationId);
        if (activeKeys >= 10) {
            throw new BusinessException("KEY_LIMIT_REACHED", "Maximum number of API keys reached (10)");
        }

        // Generate the API key
        String prefix = "test".equalsIgnoreCase(request.getEnvironment()) ? TEST_PREFIX : LIVE_PREFIX;
        String rawKey = generateSecureKey();
        String fullKey = prefix + rawKey;
        String keyHash = passwordEncoder.encode(fullKey);

        // Validate scopes
        List<String> validScopes = validateScopes(request.getScopes());

        ApiKey apiKey = ApiKey.builder()
                .organization(org)
                .name(request.getName())
                .keyPrefix(prefix)
                .keyHash(keyHash)
                .scopes(validScopes)
                .rateLimit(request.getRateLimit() != null ? request.getRateLimit() : 1000)
                .expiresAt(request.getExpiresAt())
                .createdBy(user)
                .build();

        apiKey = apiKeyRepository.save(apiKey);

        auditService.logAsync("ApiKey", apiKey.getId(), "CREATE", null,
                Map.of("name", request.getName(), "scopes", validScopes));

        log.info("Created API key {} for org {}", apiKey.getName(), organizationId);

        // Return response with full key (only time it's visible)
        ApiKeyResponse response = toResponse(apiKey);
        response.setKey(fullKey);
        response.setMessage("API key created. Copy this key - you won't be able to see it again.");

        return response;
    }

    /**
     * Rotate an API key (generate new key, invalidate old).
     */
    @Transactional
    public ApiKeyResponse rotateApiKey(UUID apiKeyId, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "api_keys:manage");

        ApiKey apiKey = apiKeyRepository.findById(apiKeyId)
                .orElseThrow(() -> new ResourceNotFoundException("ApiKey", "id", apiKeyId));

        if (!apiKey.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("API key does not belong to organization");
        }

        // Generate new key
        String rawKey = generateSecureKey();
        String fullKey = apiKey.getKeyPrefix() + rawKey;
        String newHash = passwordEncoder.encode(fullKey);

        apiKey.setKeyHash(newHash);
        // Reset usage for the new key
        apiKey.setUsageCount(0L);
        apiKey.setLastUsedAt(null);

        apiKey = apiKeyRepository.save(apiKey);

        auditService.logAsync("ApiKey", apiKey.getId(), "UPDATE", null,
                Map.of("action", "rotated"));

        log.info("Rotated API key {} for org {}", apiKey.getName(), organizationId);

        ApiKeyResponse response = toResponse(apiKey);
        response.setKey(fullKey);
        response.setMessage("API key rotated. Copy this new key - you won't be able to see it again.");

        return response;
    }

    /**
     * Revoke (deactivate) an API key.
     */
    @Transactional
    public void revokeApiKey(UUID apiKeyId, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "api_keys:manage");

        ApiKey apiKey = apiKeyRepository.findById(apiKeyId)
                .orElseThrow(() -> new ResourceNotFoundException("ApiKey", "id", apiKeyId));

        if (!apiKey.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("API key does not belong to organization");
        }

        apiKey.setIsActive(false);
        apiKeyRepository.save(apiKey);

        auditService.logAsync("ApiKey", apiKey.getId(), "UPDATE", null,
                Map.of("action", "revoked"));

        log.info("Revoked API key {} for org {}", apiKey.getName(), organizationId);
    }

    /**
     * Delete an API key.
     */
    @Transactional
    public void deleteApiKey(UUID apiKeyId, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "api_keys:manage");

        ApiKey apiKey = apiKeyRepository.findById(apiKeyId)
                .orElseThrow(() -> new ResourceNotFoundException("ApiKey", "id", apiKeyId));

        if (!apiKey.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("API key does not belong to organization");
        }

        String name = apiKey.getName();
        apiKeyRepository.delete(apiKey);

        auditService.logAsync("ApiKey", apiKeyId, "DELETE", null,
                Map.of("name", name));

        log.info("Deleted API key {} for org {}", name, organizationId);
    }

    /**
     * Get usage statistics for an API key.
     */
    @Transactional(readOnly = true)
    public ApiKeyUsageResponse getUsageStats(UUID apiKeyId, UUID organizationId, UUID userId, int days) {
        validateAccess(organizationId, userId, "api_keys:view");

        ApiKey apiKey = apiKeyRepository.findById(apiKeyId)
                .orElseThrow(() -> new ResourceNotFoundException("ApiKey", "id", apiKeyId));

        if (!apiKey.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("API key does not belong to organization");
        }

        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);

        long totalRequests = apiUsageRepository.countRequestsSince(apiKeyId, since);
        long errors = apiUsageRepository.countErrors(apiKeyId, since);
        Double avgResponseTime = apiUsageRepository.getAverageResponseTime(apiKeyId, since);

        // Get endpoint usage
        List<Object[]> endpointData = apiUsageRepository.getEndpointUsage(apiKeyId, since);
        List<ApiKeyUsageResponse.EndpointUsage> endpointUsage = endpointData.stream()
                .limit(10)
                .map(row -> ApiKeyUsageResponse.EndpointUsage.builder()
                        .endpoint((String) row[0])
                        .count((Long) row[1])
                        .build())
                .collect(Collectors.toList());

        // Get daily usage
        List<Object[]> dailyData = apiUsageRepository.getDailyUsage(apiKeyId, since);
        List<ApiKeyUsageResponse.DailyUsage> dailyUsage = dailyData.stream()
                .map(row -> ApiKeyUsageResponse.DailyUsage.builder()
                        .date(row[0].toString())
                        .count((Long) row[1])
                        .build())
                .collect(Collectors.toList());

        return ApiKeyUsageResponse.builder()
                .apiKeyId(apiKeyId)
                .totalRequests(totalRequests)
                .successfulRequests(totalRequests - errors)
                .failedRequests(errors)
                .averageResponseTimeMs(avgResponseTime)
                .errorRate(totalRequests > 0 ? (errors * 100.0) / totalRequests : 0)
                .endpointUsage(endpointUsage)
                .dailyUsage(dailyUsage)
                .build();
    }

    /**
     * Validate API key for authentication.
     */
    @Transactional
    public Optional<ApiKey> validateApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() < 12) {
            return Optional.empty();
        }

        // Extract prefix
        String prefix = apiKey.substring(0, apiKey.indexOf("_", 4) + 1);
        if (!prefix.equals(LIVE_PREFIX) && !prefix.equals(TEST_PREFIX)) {
            return Optional.empty();
        }

        // Find key by prefix pattern match
        Optional<ApiKey> keyOpt = apiKeyRepository.findActiveByKeyPrefix(prefix, Instant.now());
        if (keyOpt.isEmpty()) {
            return Optional.empty();
        }

        ApiKey key = keyOpt.get();

        // Verify hash
        if (!passwordEncoder.matches(apiKey, key.getKeyHash())) {
            // Try all keys with this prefix (prefix alone may not be unique)
            List<ApiKey> allKeys = apiKeyRepository.findByOrganization_IdAndIsActiveTrue(key.getOrganization().getId());
            for (ApiKey k : allKeys) {
                if (k.getKeyPrefix().equals(prefix) && passwordEncoder.matches(apiKey, k.getKeyHash())) {
                    k.recordUsage();
                    apiKeyRepository.save(k);
                    return Optional.of(k);
                }
            }
            return Optional.empty();
        }

        // Record usage
        key.recordUsage();
        apiKeyRepository.save(key);

        return Optional.of(key);
    }

    /**
     * Record API usage.
     */
    @Transactional
    public void recordUsage(UUID apiKeyId, String endpoint, String method, int statusCode,
                            int responseTimeMs, String ipAddress, String userAgent) {
        ApiKey apiKey = apiKeyRepository.findById(apiKeyId).orElse(null);
        if (apiKey == null) return;

        ApiUsage usage = ApiUsage.builder()
                .apiKey(apiKey)
                .endpoint(endpoint)
                .method(method)
                .statusCode(statusCode)
                .responseTimeMs(responseTimeMs)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .build();

        apiUsageRepository.save(usage);
    }

    /**
     * Check rate limit for an API key.
     */
    @Transactional(readOnly = true)
    public boolean isRateLimited(UUID apiKeyId) {
        ApiKey apiKey = apiKeyRepository.findById(apiKeyId).orElse(null);
        if (apiKey == null) return true;

        Instant oneHourAgo = Instant.now().minus(1, ChronoUnit.HOURS);
        long requestCount = apiUsageRepository.countRequestsSince(apiKeyId, oneHourAgo);

        return requestCount >= apiKey.getRateLimit();
    }

    // --- Private Helper Methods ---

    private void validateAccess(UUID organizationId, UUID userId, String permission) {
        organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        OrganizationMember member = organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this organization"));

        List<String> permissions = member.getRole().getPermissions();
        if (!permissions.contains("*") && !permissions.contains(permission)) {
            throw new ForbiddenException("Insufficient permissions");
        }
    }

    private String generateSecureKey() {
        byte[] bytes = new byte[KEY_LENGTH];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private List<String> validateScopes(List<String> scopes) {
        if (scopes == null || scopes.isEmpty()) {
            return List.of("read");
        }

        List<String> validScopes = List.of("read", "write", "admin");
        return scopes.stream()
                .filter(validScopes::contains)
                .distinct()
                .collect(Collectors.toList());
    }

    private ApiKeyResponse toResponse(ApiKey apiKey) {
        return ApiKeyResponse.builder()
                .id(apiKey.getId())
                .name(apiKey.getName())
                .keyPrefix(apiKey.getKeyPrefix())
                .scopes(apiKey.getScopes())
                .rateLimit(apiKey.getRateLimit())
                .lastUsedAt(apiKey.getLastUsedAt())
                .usageCount(apiKey.getUsageCount())
                .expiresAt(apiKey.getExpiresAt())
                .isActive(apiKey.getIsActive())
                .createdAt(apiKey.getCreatedAt())
                .createdBy(apiKey.getCreatedBy() != null ? apiKey.getCreatedBy().getId() : null)
                .build();
    }
}
