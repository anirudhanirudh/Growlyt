package com.growlyt.module.auth.repository;

import com.growlyt.module.auth.entity.Session;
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
 * Repository for Session entity operations.
 */
@Repository
public interface SessionRepository extends JpaRepository<Session, UUID> {

    /**
     * Find session by refresh token hash.
     */
    Optional<Session> findByRefreshTokenHash(String refreshTokenHash);

    /**
     * Find active session by refresh token hash.
     */
    @Query("SELECT s FROM Session s WHERE s.refreshTokenHash = :tokenHash AND s.revokedAt IS NULL AND s.expiresAt > :now")
    Optional<Session> findActiveByRefreshTokenHash(@Param("tokenHash") String tokenHash, @Param("now") Instant now);

    /**
     * Find all sessions for a user.
     */
    List<Session> findByUser_Id(UUID userId);

    /**
     * Find all active sessions for a user.
     */
    @Query("SELECT s FROM Session s WHERE s.user.id = :userId AND s.revokedAt IS NULL AND s.expiresAt > :now")
    List<Session> findActiveByUserId(@Param("userId") UUID userId, @Param("now") Instant now);

    /**
     * Count active sessions for a user.
     */
    @Query("SELECT COUNT(s) FROM Session s WHERE s.user.id = :userId AND s.revokedAt IS NULL AND s.expiresAt > :now")
    long countActiveByUserId(@Param("userId") UUID userId, @Param("now") Instant now);

    /**
     * Revoke all sessions for a user.
     */
    @Modifying
    @Query("UPDATE Session s SET s.revokedAt = :now WHERE s.user.id = :userId AND s.revokedAt IS NULL")
    int revokeAllByUserId(@Param("userId") UUID userId, @Param("now") Instant now);

    /**
     * Revoke a specific session.
     */
    @Modifying
    @Query("UPDATE Session s SET s.revokedAt = :now WHERE s.id = :sessionId AND s.revokedAt IS NULL")
    int revokeById(@Param("sessionId") UUID sessionId, @Param("now") Instant now);

    /**
     * Delete expired and revoked sessions (cleanup).
     */
    @Modifying
    @Query("DELETE FROM Session s WHERE s.expiresAt < :cutoff OR (s.revokedAt IS NOT NULL AND s.revokedAt < :cutoff)")
    int deleteOldSessions(@Param("cutoff") Instant cutoff);
}
