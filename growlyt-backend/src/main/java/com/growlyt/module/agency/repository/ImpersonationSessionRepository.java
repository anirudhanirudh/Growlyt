package com.growlyt.module.agency.repository;

import com.growlyt.module.agency.entity.ImpersonationSession;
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

/**
 * Repository for ImpersonationSession entities.
 */
@Repository
public interface ImpersonationSessionRepository extends JpaRepository<ImpersonationSession, UUID> {

    /**
     * Find session by token hash.
     */
    Optional<ImpersonationSession> findBySessionTokenHash(String tokenHash);

    /**
     * Find active session for user.
     */
    @Query("SELECT s FROM ImpersonationSession s WHERE s.agencyUser.id = :userId AND s.endedAt IS NULL AND s.expiresAt > :now")
    Optional<ImpersonationSession> findActiveByUserId(@Param("userId") UUID userId, @Param("now") Instant now);

    /**
     * Find active sessions for agency.
     */
    @Query("SELECT s FROM ImpersonationSession s WHERE s.agency.id = :agencyId AND s.endedAt IS NULL AND s.expiresAt > :now")
    List<ImpersonationSession> findActiveByAgencyId(@Param("agencyId") UUID agencyId, @Param("now") Instant now);

    /**
     * Find active sessions for client.
     */
    @Query("SELECT s FROM ImpersonationSession s WHERE s.client.id = :clientId AND s.endedAt IS NULL AND s.expiresAt > :now")
    List<ImpersonationSession> findActiveByClientId(@Param("clientId") UUID clientId, @Param("now") Instant now);

    /**
     * Find all sessions for user.
     */
    Page<ImpersonationSession> findByAgencyUserIdOrderByStartedAtDesc(UUID userId, Pageable pageable);

    /**
     * Find all sessions for client.
     */
    Page<ImpersonationSession> findByClientIdOrderByStartedAtDesc(UUID clientId, Pageable pageable);

    /**
     * Find all sessions for agency.
     */
    Page<ImpersonationSession> findByAgencyIdOrderByStartedAtDesc(UUID agencyId, Pageable pageable);

    /**
     * End expired sessions.
     */
    @Modifying
    @Query("UPDATE ImpersonationSession s SET s.endedAt = :now WHERE s.endedAt IS NULL AND s.expiresAt < :now")
    int endExpiredSessions(@Param("now") Instant now);

    /**
     * End all active sessions for user.
     */
    @Modifying
    @Query("UPDATE ImpersonationSession s SET s.endedAt = :now WHERE s.agencyUser.id = :userId AND s.endedAt IS NULL")
    int endAllSessionsForUser(@Param("userId") UUID userId, @Param("now") Instant now);

    /**
     * Count active sessions for agency.
     */
    @Query("SELECT COUNT(s) FROM ImpersonationSession s WHERE s.agency.id = :agencyId AND s.endedAt IS NULL AND s.expiresAt > :now")
    long countActiveByAgencyId(@Param("agencyId") UUID agencyId, @Param("now") Instant now);

    /**
     * Find session with client and agency details.
     */
    @Query("SELECT s FROM ImpersonationSession s JOIN FETCH s.agency JOIN FETCH s.client WHERE s.id = :id")
    Optional<ImpersonationSession> findByIdWithDetails(@Param("id") UUID id);

    /**
     * Find session by token with details.
     */
    @Query("SELECT s FROM ImpersonationSession s JOIN FETCH s.agency JOIN FETCH s.client JOIN FETCH s.agencyUser " +
           "WHERE s.sessionTokenHash = :tokenHash")
    Optional<ImpersonationSession> findBySessionTokenHashWithDetails(@Param("tokenHash") String tokenHash);
}
