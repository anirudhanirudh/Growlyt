package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.FormEvent;
import com.growlyt.module.cro.entity.FormEventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for FormEvent entities.
 */
@Repository
public interface FormEventRepository extends JpaRepository<FormEvent, UUID> {

    List<FormEvent> findByWebsiteIdAndFormIdOrderByCreatedAtDesc(UUID websiteId, String formId);

    List<FormEvent> findByVisitorId(String visitorId);

    @Query("SELECT f.eventType, COUNT(f) FROM FormEvent f WHERE f.websiteId = :websiteId AND f.formId = :formId " +
           "AND f.createdAt >= :since GROUP BY f.eventType")
    List<Object[]> countEventsByType(@Param("websiteId") UUID websiteId,
                                     @Param("formId") String formId,
                                     @Param("since") Instant since);

    @Query("SELECT f.fieldName, f.eventType, COUNT(f), AVG(f.timeSpent) FROM FormEvent f " +
           "WHERE f.websiteId = :websiteId AND f.formId = :formId AND f.fieldName IS NOT NULL " +
           "AND f.createdAt >= :since GROUP BY f.fieldName, f.eventType ORDER BY f.fieldName")
    List<Object[]> getFieldAnalytics(@Param("websiteId") UUID websiteId,
                                     @Param("formId") String formId,
                                     @Param("since") Instant since);

    @Modifying
    @Query("DELETE FROM FormEvent f WHERE f.createdAt < :before")
    void deleteOldEvents(@Param("before") Instant before);
}
