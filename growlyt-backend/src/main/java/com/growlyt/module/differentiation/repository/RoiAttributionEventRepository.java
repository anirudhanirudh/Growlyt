package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.RoiAttributionEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for RoiAttributionEvent entity.
 */
@Repository
public interface RoiAttributionEventRepository extends JpaRepository<RoiAttributionEvent, UUID> {

    List<RoiAttributionEvent> findByContentRoi_Id(UUID contentRoiId);

    Page<RoiAttributionEvent> findByOrganization_IdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    @Query("SELECT rae FROM RoiAttributionEvent rae WHERE rae.contentRoi.id = :contentRoiId " +
           "ORDER BY rae.createdAt DESC")
    List<RoiAttributionEvent> findByContentRoiOrderByCreatedAtDesc(UUID contentRoiId, Pageable pageable);

    @Query("SELECT SUM(rae.attributedValue) FROM RoiAttributionEvent rae " +
           "WHERE rae.contentRoi.id = :contentRoiId AND rae.eventType = :eventType")
    BigDecimal sumValueByContentRoiAndEventType(UUID contentRoiId, RoiAttributionEvent.EventType eventType);

    @Query("SELECT COUNT(rae) FROM RoiAttributionEvent rae " +
           "WHERE rae.contentRoi.id = :contentRoiId AND rae.eventType = :eventType")
    long countByContentRoiAndEventType(UUID contentRoiId, RoiAttributionEvent.EventType eventType);

    @Query("SELECT rae FROM RoiAttributionEvent rae WHERE rae.organization.id = :orgId " +
           "AND rae.createdAt >= :since ORDER BY rae.createdAt DESC")
    List<RoiAttributionEvent> findRecentByOrganization(UUID orgId, Instant since, Pageable pageable);
}
