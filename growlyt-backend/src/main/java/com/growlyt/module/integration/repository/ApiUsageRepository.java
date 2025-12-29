package com.growlyt.module.integration.repository;

import com.growlyt.module.integration.entity.ApiUsage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for ApiUsage entity.
 */
@Repository
public interface ApiUsageRepository extends JpaRepository<ApiUsage, UUID> {

    /**
     * Find usage logs for an API key.
     */
    Page<ApiUsage> findByApiKey_IdOrderByCreatedAtDesc(UUID apiKeyId, Pageable pageable);

    /**
     * Count requests for an API key within a time window (for rate limiting).
     */
    @Query("SELECT COUNT(u) FROM ApiUsage u WHERE u.apiKey.id = :keyId AND u.createdAt > :since")
    long countRequestsSince(@Param("keyId") UUID apiKeyId, @Param("since") Instant since);

    /**
     * Get request count by endpoint for an API key.
     */
    @Query("SELECT u.endpoint, COUNT(u) FROM ApiUsage u WHERE u.apiKey.id = :keyId " +
           "AND u.createdAt > :since GROUP BY u.endpoint ORDER BY COUNT(u) DESC")
    List<Object[]> getEndpointUsage(@Param("keyId") UUID apiKeyId, @Param("since") Instant since);

    /**
     * Get average response time for an API key.
     */
    @Query("SELECT AVG(u.responseTimeMs) FROM ApiUsage u WHERE u.apiKey.id = :keyId AND u.createdAt > :since")
    Double getAverageResponseTime(@Param("keyId") UUID apiKeyId, @Param("since") Instant since);

    /**
     * Get usage statistics by day.
     */
    @Query("SELECT CAST(u.createdAt AS DATE) as day, COUNT(u) FROM ApiUsage u " +
           "WHERE u.apiKey.id = :keyId AND u.createdAt > :since " +
           "GROUP BY CAST(u.createdAt AS DATE) ORDER BY day")
    List<Object[]> getDailyUsage(@Param("keyId") UUID apiKeyId, @Param("since") Instant since);

    /**
     * Get error rate for an API key.
     */
    @Query("SELECT COUNT(u) FROM ApiUsage u WHERE u.apiKey.id = :keyId AND u.createdAt > :since " +
           "AND u.statusCode >= 400")
    long countErrors(@Param("keyId") UUID apiKeyId, @Param("since") Instant since);

    /**
     * Delete old usage logs.
     */
    @Query("DELETE FROM ApiUsage u WHERE u.createdAt < :threshold")
    void deleteOldLogs(@Param("threshold") Instant threshold);
}
