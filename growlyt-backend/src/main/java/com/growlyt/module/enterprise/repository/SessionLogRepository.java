package com.growlyt.module.enterprise.repository;

import com.growlyt.module.enterprise.entity.SessionLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SessionLogRepository extends JpaRepository<SessionLog, UUID> {

    List<SessionLog> findByUser_IdAndIsCurrentTrue(UUID userId);

    Page<SessionLog> findByUser_IdOrderByStartedAtDesc(UUID userId, Pageable pageable);

    Optional<SessionLog> findBySessionId(String sessionId);

    @Query("SELECT sl FROM SessionLog sl WHERE sl.user.id = :userId AND sl.isCurrent = true ORDER BY sl.startedAt DESC")
    List<SessionLog> findActiveSessionsByUserId(@Param("userId") UUID userId);

    @Modifying
    @Query("UPDATE SessionLog sl SET sl.isCurrent = false, sl.endedAt = :now, sl.terminatedReason = :reason WHERE sl.user.id = :userId AND sl.isCurrent = true")
    int terminateAllUserSessions(@Param("userId") UUID userId, @Param("now") Instant now, @Param("reason") String reason);

    @Modifying
    @Query("UPDATE SessionLog sl SET sl.isCurrent = false, sl.endedAt = :now, sl.terminatedReason = :reason WHERE sl.sessionId = :sessionId")
    int terminateSession(@Param("sessionId") String sessionId, @Param("now") Instant now, @Param("reason") String reason);

    long countByUser_IdAndIsCurrentTrue(UUID userId);

    @Query("SELECT sl FROM SessionLog sl WHERE sl.user.id = :userId AND sl.isCurrent = true ORDER BY sl.startedAt ASC LIMIT 1")
    Optional<SessionLog> findOldestActiveSession(@Param("userId") UUID userId);

    Page<SessionLog> findByOrganization_IdOrderByStartedAtDesc(UUID organizationId, Pageable pageable);

    @Modifying
    @Query("DELETE FROM SessionLog sl WHERE sl.endedAt < :cutoffDate")
    int deleteOldSessions(@Param("cutoffDate") Instant cutoffDate);
}
