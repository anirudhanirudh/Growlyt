package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.ExperimentEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for ExperimentEvent entities.
 */
@Repository
public interface ExperimentEventRepository extends JpaRepository<ExperimentEvent, UUID> {

    List<ExperimentEvent> findByExperimentId(UUID experimentId);

    List<ExperimentEvent> findByExperimentIdAndVariantId(UUID experimentId, UUID variantId);

    List<ExperimentEvent> findByExperimentIdAndEventType(UUID experimentId, String eventType);

    @Query("SELECT COUNT(DISTINCT e.visitorId) FROM ExperimentEvent e WHERE e.experimentId = :experimentId AND e.variantId = :variantId AND e.eventType = 'impression'")
    long countUniqueVisitorsByVariant(@Param("experimentId") UUID experimentId, @Param("variantId") UUID variantId);

    @Query("SELECT COUNT(DISTINCT e.visitorId) FROM ExperimentEvent e WHERE e.experimentId = :experimentId AND e.variantId = :variantId AND e.eventType = 'conversion'")
    long countConversionsByVariant(@Param("experimentId") UUID experimentId, @Param("variantId") UUID variantId);

    @Query("SELECT SUM(e.eventValue) FROM ExperimentEvent e WHERE e.experimentId = :experimentId AND e.variantId = :variantId AND e.eventType = 'conversion'")
    java.math.BigDecimal sumRevenueByVariant(@Param("experimentId") UUID experimentId, @Param("variantId") UUID variantId);

    @Query("SELECT DISTINCT e.visitorId FROM ExperimentEvent e WHERE e.experimentId = :experimentId AND e.variantId = :variantId")
    List<String> findDistinctVisitorsByVariant(@Param("experimentId") UUID experimentId, @Param("variantId") UUID variantId);

    @Query("SELECT COUNT(e) FROM ExperimentEvent e WHERE e.experimentId = :experimentId AND e.createdAt >= :since")
    long countEventsSince(@Param("experimentId") UUID experimentId, @Param("since") Instant since);

    @Query("SELECT e.variantId, COUNT(DISTINCT e.visitorId) as visitors, " +
           "SUM(CASE WHEN e.eventType = 'conversion' THEN 1 ELSE 0 END) as conversions " +
           "FROM ExperimentEvent e WHERE e.experimentId = :experimentId GROUP BY e.variantId")
    List<Object[]> getVariantStats(@Param("experimentId") UUID experimentId);

    boolean existsByExperimentIdAndVisitorIdAndEventType(UUID experimentId, String visitorId, String eventType);
}
