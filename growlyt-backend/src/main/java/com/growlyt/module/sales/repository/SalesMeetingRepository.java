package com.growlyt.module.sales.repository;

import com.growlyt.module.sales.entity.SalesMeeting;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SalesMeeting entity.
 */
@Repository
public interface SalesMeetingRepository extends JpaRepository<SalesMeeting, UUID> {

    Page<SalesMeeting> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<SalesMeeting> findByIdAndOrganizationId(UUID id, UUID organizationId);

    Page<SalesMeeting> findBySalesLeadId(UUID salesLeadId, Pageable pageable);

    @Query("SELECT m FROM SalesMeeting m WHERE m.organization.id = :orgId " +
            "AND m.status IN ('SCHEDULED', 'CONFIRMED', 'RESCHEDULED') " +
            "AND m.scheduledAt >= :now ORDER BY m.scheduledAt ASC")
    List<SalesMeeting> findUpcomingMeetings(
            @Param("orgId") UUID organizationId,
            @Param("now") Instant now);

    @Query("SELECT m FROM SalesMeeting m WHERE m.organization.id = :orgId " +
            "AND m.scheduledAt >= :start AND m.scheduledAt < :end")
    List<SalesMeeting> findMeetingsInDateRange(
            @Param("orgId") UUID organizationId,
            @Param("start") Instant start,
            @Param("end") Instant end);

    @Query("SELECT m FROM SalesMeeting m WHERE m.status IN ('SCHEDULED', 'CONFIRMED') " +
            "AND m.reminderSent24h = false " +
            "AND m.scheduledAt BETWEEN :now AND :threshold")
    List<SalesMeeting> findMeetingsNeeding24hReminder(
            @Param("now") Instant now,
            @Param("threshold") Instant threshold);

    @Query("SELECT m FROM SalesMeeting m WHERE m.status IN ('SCHEDULED', 'CONFIRMED') " +
            "AND m.reminderSent1h = false " +
            "AND m.scheduledAt BETWEEN :now AND :threshold")
    List<SalesMeeting> findMeetingsNeeding1hReminder(
            @Param("now") Instant now,
            @Param("threshold") Instant threshold);

    @Query("SELECT COUNT(m) FROM SalesMeeting m WHERE m.organization.id = :orgId " +
            "AND m.createdAt >= :since")
    long countBookedSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT COUNT(m) FROM SalesMeeting m WHERE m.organization.id = :orgId " +
            "AND m.status = 'COMPLETED' AND m.scheduledAt >= :since")
    long countHeldSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT COUNT(m) FROM SalesMeeting m WHERE m.organization.id = :orgId " +
            "AND m.status = 'NO_SHOW' AND m.scheduledAt >= :since")
    long countNoShowsSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT m FROM SalesMeeting m WHERE m.hostUser.id = :userId " +
            "AND m.status IN ('SCHEDULED', 'CONFIRMED') " +
            "AND m.scheduledAt >= :start AND m.scheduledAt < :end")
    List<SalesMeeting> findHostMeetingsInRange(
            @Param("userId") UUID userId,
            @Param("start") Instant start,
            @Param("end") Instant end);

    Optional<SalesMeeting> findByCalendarEventId(String calendarEventId);
}
