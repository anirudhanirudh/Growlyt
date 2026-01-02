package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.FreeToolUsage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for FreeToolUsage entity.
 */
@Repository
public interface FreeToolUsageRepository extends JpaRepository<FreeToolUsage, UUID> {

    Page<FreeToolUsage> findByToolTypeOrderByCreatedAtDesc(FreeToolUsage.ToolType toolType, Pageable pageable);

    List<FreeToolUsage> findBySessionId(String sessionId);

    List<FreeToolUsage> findByEmail(String email);

    @Query("SELECT COUNT(ftu) FROM FreeToolUsage ftu WHERE ftu.toolType = :toolType " +
           "AND ftu.createdAt >= :since")
    long countByToolTypeSince(FreeToolUsage.ToolType toolType, Instant since);

    @Query("SELECT COUNT(ftu) FROM FreeToolUsage ftu WHERE ftu.createdAt >= :since " +
           "AND ftu.convertedToTrial = true")
    long countConversionsSince(Instant since);

    @Query("SELECT ftu.toolType, COUNT(ftu) FROM FreeToolUsage ftu " +
           "WHERE ftu.createdAt >= :since GROUP BY ftu.toolType")
    List<Object[]> countByToolTypeSinceGrouped(Instant since);

    @Query("SELECT COUNT(DISTINCT ftu.sessionId) FROM FreeToolUsage ftu " +
           "WHERE ftu.createdAt >= :since")
    long countUniqueSessionsSince(Instant since);

    @Query("SELECT ftu FROM FreeToolUsage ftu WHERE ftu.email = :email " +
           "AND ftu.convertedToTrial = false ORDER BY ftu.createdAt DESC")
    List<FreeToolUsage> findUnconvertedByEmail(String email);
}
