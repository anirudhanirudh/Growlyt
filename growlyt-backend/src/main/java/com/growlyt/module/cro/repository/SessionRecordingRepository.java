package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.DeviceType;
import com.growlyt.module.cro.entity.SessionRecording;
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
 * Repository for SessionRecording entities.
 */
@Repository
public interface SessionRecordingRepository extends JpaRepository<SessionRecording, UUID> {

    Page<SessionRecording> findByWebsiteIdOrderByStartedAtDesc(UUID websiteId, Pageable pageable);

    Page<SessionRecording> findByOrganizationIdOrderByStartedAtDesc(UUID organizationId, Pageable pageable);

    Optional<SessionRecording> findByIdAndOrganizationId(UUID id, UUID organizationId);

    Optional<SessionRecording> findBySessionId(String sessionId);

    @Query("SELECT s FROM SessionRecording s WHERE s.websiteId = :websiteId " +
           "AND (:converted IS NULL OR s.converted = :converted) " +
           "AND (:minDuration IS NULL OR s.durationSeconds >= :minDuration) " +
           "AND (:minFrustration IS NULL OR s.frustrationScore >= :minFrustration) " +
           "AND (:deviceType IS NULL OR s.deviceType = :deviceType) " +
           "AND (:startDate IS NULL OR s.startedAt >= :startDate) " +
           "AND (:endDate IS NULL OR s.startedAt <= :endDate) " +
           "ORDER BY s.startedAt DESC")
    Page<SessionRecording> findByFilters(@Param("websiteId") UUID websiteId,
                                         @Param("converted") Boolean converted,
                                         @Param("minDuration") Integer minDuration,
                                         @Param("minFrustration") Integer minFrustration,
                                         @Param("deviceType") DeviceType deviceType,
                                         @Param("startDate") Instant startDate,
                                         @Param("endDate") Instant endDate,
                                         Pageable pageable);

    List<SessionRecording> findByWebsiteIdAndIsStarredTrue(UUID websiteId);

    @Query("SELECT AVG(s.durationSeconds) FROM SessionRecording s WHERE s.websiteId = :websiteId " +
           "AND s.startedAt >= :since")
    Double avgDurationSince(@Param("websiteId") UUID websiteId, @Param("since") Instant since);

    @Query("SELECT COUNT(s) FROM SessionRecording s WHERE s.websiteId = :websiteId AND s.converted = true " +
           "AND s.startedAt >= :since")
    long countConvertedSince(@Param("websiteId") UUID websiteId, @Param("since") Instant since);

    @Query("SELECT COUNT(s) FROM SessionRecording s WHERE s.websiteId = :websiteId " +
           "AND s.frustrationScore >= :minScore AND s.startedAt >= :since")
    long countFrustratedSince(@Param("websiteId") UUID websiteId,
                              @Param("minScore") Integer minScore,
                              @Param("since") Instant since);

    void deleteByStartedAtBefore(Instant before);
}
