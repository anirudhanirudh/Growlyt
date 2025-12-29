package com.growlyt.module.assistant.repository;

import com.growlyt.module.assistant.entity.AssistantTokenUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AI assistant token usage tracking.
 */
@Repository
public interface AssistantTokenUsageRepository extends JpaRepository<AssistantTokenUsage, UUID> {

    /**
     * Find usage for a specific day.
     */
    Optional<AssistantTokenUsage> findByOrganizationIdAndUserIdAndUsageDateAndModel(
            UUID organizationId, UUID userId, LocalDate usageDate, String model);

    /**
     * Find usage for a user on a date.
     */
    List<AssistantTokenUsage> findByUserIdAndUsageDate(UUID userId, LocalDate usageDate);

    /**
     * Find usage for an organization within a date range.
     */
    @Query("SELECT u FROM AssistantTokenUsage u WHERE u.organizationId = :orgId " +
           "AND u.usageDate BETWEEN :startDate AND :endDate ORDER BY u.usageDate DESC")
    List<AssistantTokenUsage> findUsageInRange(@Param("orgId") UUID organizationId,
                                                @Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);

    /**
     * Calculate total tokens for a user today.
     */
    @Query("SELECT COALESCE(SUM(u.totalTokens), 0) FROM AssistantTokenUsage u " +
           "WHERE u.userId = :userId AND u.usageDate = :date")
    Integer getTotalTokensForUserToday(@Param("userId") UUID userId, @Param("date") LocalDate date);

    /**
     * Calculate total tokens for an organization today.
     */
    @Query("SELECT COALESCE(SUM(u.totalTokens), 0) FROM AssistantTokenUsage u " +
           "WHERE u.organizationId = :orgId AND u.usageDate = :date")
    Integer getTotalTokensForOrgToday(@Param("orgId") UUID organizationId, @Param("date") LocalDate date);

    /**
     * Calculate total messages for a user today.
     */
    @Query("SELECT COALESCE(SUM(u.messageCount), 0) FROM AssistantTokenUsage u " +
           "WHERE u.userId = :userId AND u.usageDate = :date")
    Integer getTotalMessagesForUserToday(@Param("userId") UUID userId, @Param("date") LocalDate date);

    /**
     * Calculate total cost for an organization in a period.
     */
    @Query("SELECT COALESCE(SUM(u.estimatedCostUsd), 0) FROM AssistantTokenUsage u " +
           "WHERE u.organizationId = :orgId AND u.usageDate BETWEEN :startDate AND :endDate")
    BigDecimal getTotalCostForPeriod(@Param("orgId") UUID organizationId,
                                      @Param("startDate") LocalDate startDate,
                                      @Param("endDate") LocalDate endDate);

    /**
     * Get daily usage summary for an organization.
     */
    @Query("SELECT u.usageDate as date, SUM(u.totalTokens) as tokens, SUM(u.messageCount) as messages " +
           "FROM AssistantTokenUsage u WHERE u.organizationId = :orgId " +
           "AND u.usageDate BETWEEN :startDate AND :endDate " +
           "GROUP BY u.usageDate ORDER BY u.usageDate")
    List<Object[]> getDailyUsageSummary(@Param("orgId") UUID organizationId,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    /**
     * Delete old usage records.
     */
    @Query("DELETE FROM AssistantTokenUsage u WHERE u.usageDate < :cutoff")
    int deleteOldUsageRecords(@Param("cutoff") LocalDate cutoff);
}
