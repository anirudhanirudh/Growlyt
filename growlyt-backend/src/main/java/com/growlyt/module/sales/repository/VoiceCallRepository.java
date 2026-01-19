package com.growlyt.module.sales.repository;

import com.growlyt.module.sales.entity.VoiceCall;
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
 * Repository for VoiceCall entity.
 */
@Repository
public interface VoiceCallRepository extends JpaRepository<VoiceCall, UUID> {

    Page<VoiceCall> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<VoiceCall> findByIdAndOrganizationId(UUID id, UUID organizationId);

    Page<VoiceCall> findBySalesLeadId(UUID salesLeadId, Pageable pageable);

    @Query("SELECT v FROM VoiceCall v WHERE v.organization.id = :orgId AND v.status = :status")
    Page<VoiceCall> findByOrganizationIdAndStatus(
            @Param("orgId") UUID organizationId,
            @Param("status") String status,
            Pageable pageable);

    @Query("SELECT v FROM VoiceCall v WHERE v.organization.id = :orgId " +
            "AND v.status IN ('DIALING', 'RINGING', 'IN_PROGRESS', 'HUMAN_ANSWERED')")
    List<VoiceCall> findActiveCalls(@Param("orgId") UUID organizationId);

    @Query("SELECT v FROM VoiceCall v WHERE v.organization.id = :orgId " +
            "AND v.startedAt >= :since AND v.startedAt < :until")
    List<VoiceCall> findCallsInDateRange(
            @Param("orgId") UUID organizationId,
            @Param("since") Instant since,
            @Param("until") Instant until);

    @Query("SELECT COUNT(v) FROM VoiceCall v WHERE v.organization.id = :orgId " +
            "AND v.startedAt >= :since")
    long countCallsSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT COUNT(v) FROM VoiceCall v WHERE v.organization.id = :orgId " +
            "AND v.answeredAt IS NOT NULL AND v.startedAt >= :since")
    long countAnsweredCallsSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT SUM(v.durationSeconds) FROM VoiceCall v WHERE v.organization.id = :orgId " +
            "AND v.startedAt >= :since AND v.durationSeconds IS NOT NULL")
    Long sumCallDurationSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT COUNT(v) FROM VoiceCall v WHERE v.organization.id = :orgId " +
            "AND v.outcome = 'MEETING_BOOKED' AND v.startedAt >= :since")
    long countMeetingsBookedSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT v FROM VoiceCall v WHERE v.agent.id = :agentId " +
            "AND v.startedAt >= :since ORDER BY v.startedAt DESC")
    List<VoiceCall> findByAgentSince(
            @Param("agentId") UUID agentId,
            @Param("since") Instant since);

    Optional<VoiceCall> findByProviderCallId(String providerCallId);
}
