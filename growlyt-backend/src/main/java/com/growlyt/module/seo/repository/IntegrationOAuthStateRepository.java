package com.growlyt.module.seo.repository;

import com.growlyt.module.seo.entity.IntegrationOAuthState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IntegrationOAuthStateRepository extends JpaRepository<IntegrationOAuthState, UUID> {

    Optional<IntegrationOAuthState> findByStateToken(String stateToken);

    @Query("SELECT s FROM IntegrationOAuthState s WHERE s.stateToken = :token " +
           "AND s.used = false AND s.expiresAt > :now")
    Optional<IntegrationOAuthState> findValidState(@Param("token") String stateToken, @Param("now") Instant now);

    @Modifying
    @Query("DELETE FROM IntegrationOAuthState s WHERE s.expiresAt < :now")
    int deleteExpiredStates(@Param("now") Instant now);
}
