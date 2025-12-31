package com.growlyt.module.reporting.repository;

import com.growlyt.module.reporting.entity.ScheduledReport;
import com.growlyt.module.reporting.entity.ScheduleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface ScheduledReportRepository extends JpaRepository<ScheduledReport, UUID> {

    Page<ScheduledReport> findByOrganizationId(UUID organizationId, Pageable pageable);

    List<ScheduledReport> findByReportId(UUID reportId);

    @Query("SELECT s FROM ScheduledReport s WHERE s.isActive = true AND s.nextSendAt <= :now ORDER BY s.nextSendAt ASC")
    List<ScheduledReport> findDueReports(@Param("now") Instant now);

    @Query("SELECT s FROM ScheduledReport s WHERE s.organizationId = :orgId AND s.isActive = true")
    List<ScheduledReport> findActiveByOrganization(@Param("orgId") UUID organizationId);

    @Query("SELECT s FROM ScheduledReport s WHERE s.organizationId = :orgId AND s.scheduleType = :type")
    List<ScheduledReport> findByOrganizationAndType(
            @Param("orgId") UUID organizationId,
            @Param("type") ScheduleType type);

    @Modifying
    @Transactional
    @Query("UPDATE ScheduledReport s SET s.nextSendAt = :nextSendAt, s.lastSentAt = :now, s.retryCount = 0 WHERE s.id = :id")
    int updateAfterSuccessfulSend(
            @Param("id") UUID id,
            @Param("now") Instant now,
            @Param("nextSendAt") Instant nextSendAt);

    @Modifying
    @Transactional
    @Query("UPDATE ScheduledReport s SET s.retryCount = s.retryCount + 1 WHERE s.id = :id")
    int incrementRetryCount(@Param("id") UUID id);

    @Modifying
    @Transactional
    @Query("UPDATE ScheduledReport s SET s.isActive = false WHERE s.id = :id")
    int deactivate(@Param("id") UUID id);
}
