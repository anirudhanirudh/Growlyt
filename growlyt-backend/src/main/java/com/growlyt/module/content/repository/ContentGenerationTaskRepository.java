package com.growlyt.module.content.repository;

import com.growlyt.module.content.entity.ContentGenerationTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContentGenerationTaskRepository extends JpaRepository<ContentGenerationTask, UUID> {

    Optional<ContentGenerationTask> findByIdAndOrganizationId(UUID id, UUID organizationId);

    List<ContentGenerationTask> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    List<ContentGenerationTask> findByOrganizationIdAndStatusOrderByCreatedAtDesc(UUID organizationId, String status);

    List<ContentGenerationTask> findByStatus(String status);

    Optional<ContentGenerationTask> findByBriefId(UUID briefId);

    long countByOrganizationId(UUID organizationId);

    long countByOrganizationIdAndStatus(UUID organizationId, String status);

    @Query("SELECT t FROM ContentGenerationTask t WHERE t.organization.id = :orgId ORDER BY t.createdAt DESC")
    List<ContentGenerationTask> findRecentByOrganizationId(@Param("orgId") UUID organizationId, org.springframework.data.domain.Pageable pageable);

    default List<ContentGenerationTask> findRecentByOrganizationId(UUID organizationId, int limit) {
        return findRecentByOrganizationId(organizationId, org.springframework.data.domain.PageRequest.of(0, limit));
    }
}
