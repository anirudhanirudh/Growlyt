package com.growlyt.module.content.repository;

import com.growlyt.module.content.entity.ContentCalendar;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContentCalendarRepository extends JpaRepository<ContentCalendar, UUID> {

    // Find by organization
    Page<ContentCalendar> findByOrganizationIdOrderByScheduledDateAsc(UUID organizationId, Pageable pageable);

    // Find by ID and org
    Optional<ContentCalendar> findByIdAndOrganizationId(UUID id, UUID organizationId);

    // Find by date range
    @Query("SELECT c FROM ContentCalendar c WHERE c.organization.id = :orgId " +
           "AND c.scheduledDate >= :startDate AND c.scheduledDate <= :endDate " +
           "ORDER BY c.scheduledDate ASC, c.scheduledTime ASC")
    List<ContentCalendar> findByDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // Find by month
    @Query("SELECT c FROM ContentCalendar c WHERE c.organization.id = :orgId " +
           "AND EXTRACT(YEAR FROM c.scheduledDate) = :year " +
           "AND EXTRACT(MONTH FROM c.scheduledDate) = :month " +
           "ORDER BY c.scheduledDate ASC, c.scheduledTime ASC")
    List<ContentCalendar> findByMonth(
            @Param("orgId") UUID organizationId,
            @Param("year") int year,
            @Param("month") int month);

    // Find by status
    List<ContentCalendar> findByOrganizationIdAndStatusOrderByScheduledDateAsc(UUID organizationId, String status);

    // Find overdue entries
    @Query("SELECT c FROM ContentCalendar c WHERE c.organization.id = :orgId " +
           "AND c.scheduledDate < :today " +
           "AND c.status NOT IN ('PUBLISHED', 'MISSED') " +
           "ORDER BY c.scheduledDate ASC")
    List<ContentCalendar> findOverdueEntries(@Param("orgId") UUID organizationId, @Param("today") LocalDate today);

    // Find due today
    @Query("SELECT c FROM ContentCalendar c WHERE c.organization.id = :orgId " +
           "AND c.scheduledDate = :today " +
           "ORDER BY c.scheduledTime ASC")
    List<ContentCalendar> findDueToday(@Param("orgId") UUID organizationId, @Param("today") LocalDate today);

    // Find upcoming
    @Query("SELECT c FROM ContentCalendar c WHERE c.organization.id = :orgId " +
           "AND c.scheduledDate >= :today " +
           "ORDER BY c.scheduledDate ASC, c.scheduledTime ASC")
    List<ContentCalendar> findUpcoming(@Param("orgId") UUID organizationId, @Param("today") LocalDate today, Pageable pageable);

    // Find entries needing auto-generate
    @Query("SELECT c FROM ContentCalendar c WHERE c.organization.id = :orgId " +
           "AND c.autoGenerate = true " +
           "AND c.article IS NULL " +
           "AND c.scheduledDate <= :beforeDate " +
           "ORDER BY c.scheduledDate ASC")
    List<ContentCalendar> findEntriesNeedingGeneration(@Param("orgId") UUID organizationId, @Param("beforeDate") LocalDate beforeDate);

    // Find entries needing auto-publish
    @Query("SELECT c FROM ContentCalendar c WHERE c.organization.id = :orgId " +
           "AND c.autoPublish = true " +
           "AND c.article IS NOT NULL " +
           "AND c.scheduledDate <= :today " +
           "AND c.status = 'SCHEDULED' " +
           "ORDER BY c.scheduledDate ASC, c.scheduledTime ASC")
    List<ContentCalendar> findEntriesNeedingPublish(@Param("orgId") UUID organizationId, @Param("today") LocalDate today);

    // Find by article
    Optional<ContentCalendar> findByArticleId(UUID articleId);

    // Find by brief
    Optional<ContentCalendar> findByBriefId(UUID briefId);

    // Count
    long countByOrganizationId(UUID organizationId);

    long countByOrganizationIdAndStatus(UUID organizationId, String status);

    @Query("SELECT COUNT(c) FROM ContentCalendar c WHERE c.organization.id = :orgId " +
           "AND EXTRACT(YEAR FROM c.scheduledDate) = :year " +
           "AND EXTRACT(MONTH FROM c.scheduledDate) = :month")
    long countByMonth(@Param("orgId") UUID organizationId, @Param("year") int year, @Param("month") int month);

    @Query("SELECT COUNT(c) FROM ContentCalendar c WHERE c.organization.id = :orgId " +
           "AND c.scheduledDate < :today " +
           "AND c.status NOT IN ('PUBLISHED', 'MISSED')")
    long countOverdue(@Param("orgId") UUID organizationId, @Param("today") LocalDate today);
}
