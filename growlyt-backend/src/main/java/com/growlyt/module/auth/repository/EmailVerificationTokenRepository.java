package com.growlyt.module.auth.repository;

import com.growlyt.module.auth.entity.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for EmailVerificationToken entity operations.
 */
@Repository
public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, UUID> {

    /**
     * Find token by hash.
     */
    Optional<EmailVerificationToken> findByTokenHash(String tokenHash);

    /**
     * Find valid (unused and not expired) token by hash.
     */
    @Query("SELECT t FROM EmailVerificationToken t WHERE t.tokenHash = :tokenHash AND t.usedAt IS NULL AND t.expiresAt > :now")
    Optional<EmailVerificationToken> findValidByTokenHash(@Param("tokenHash") String tokenHash, @Param("now") Instant now);

    /**
     * Find latest token for a user.
     */
    @Query("SELECT t FROM EmailVerificationToken t WHERE t.user.id = :userId ORDER BY t.createdAt DESC LIMIT 1")
    Optional<EmailVerificationToken> findLatestByUserId(@Param("userId") UUID userId);

    /**
     * Count tokens created for a user in the last hour (for rate limiting).
     */
    @Query("SELECT COUNT(t) FROM EmailVerificationToken t WHERE t.user.id = :userId AND t.createdAt > :since")
    long countRecentByUserId(@Param("userId") UUID userId, @Param("since") Instant since);

    /**
     * Mark all previous tokens for a user as used.
     */
    @Modifying
    @Query("UPDATE EmailVerificationToken t SET t.usedAt = :now WHERE t.user.id = :userId AND t.usedAt IS NULL")
    int markPreviousTokensUsed(@Param("userId") UUID userId, @Param("now") Instant now);

    /**
     * Delete expired tokens (cleanup).
     */
    @Modifying
    @Query("DELETE FROM EmailVerificationToken t WHERE t.expiresAt < :cutoff")
    int deleteExpiredTokens(@Param("cutoff") Instant cutoff);
}
