package com.growlyt.module.video.repository;

import com.growlyt.module.video.entity.ShortFormQueue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface ShortFormQueueRepository extends JpaRepository<ShortFormQueue, UUID> {

    /**
     * Find all short-form items for organization.
     */
    Page<ShortFormQueue> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find by status.
     */
    @Query("SELECT s FROM ShortFormQueue s WHERE s.organization.id = :orgId AND s.status = :status " +
            "ORDER BY s.createdAt DESC")
    List<ShortFormQueue> findByOrganizationIdAndStatus(
            @Param("orgId") UUID organizationId,
            @Param("status") String status);

    /**
     * Find short-forms from article.
     */
    List<ShortFormQueue> findBySourceArticleIdOrderByCreatedAtDesc(UUID articleId);

    /**
     * Find pending items for processing.
     */
    @Query("SELECT s FROM ShortFormQueue s WHERE s.status = 'PENDING' " +
            "ORDER BY s.createdAt ASC")
    List<ShortFormQueue> findPendingForProcessing(Pageable pageable);

    /**
     * Find items scheduled for publishing.
     */
    @Query("SELECT s FROM ShortFormQueue s WHERE s.status = 'READY' " +
            "AND s.scheduledAt IS NOT NULL AND s.scheduledAt <= :now ORDER BY s.scheduledAt ASC")
    List<ShortFormQueue> findReadyForPublishing(@Param("now") Instant now);

    /**
     * Count by status for organization.
     */
    @Query("SELECT s.status as status, COUNT(s) as count FROM ShortFormQueue s " +
            "WHERE s.organization.id = :orgId GROUP BY s.status")
    List<Object[]> countByStatusForOrganization(@Param("orgId") UUID organizationId);
}
