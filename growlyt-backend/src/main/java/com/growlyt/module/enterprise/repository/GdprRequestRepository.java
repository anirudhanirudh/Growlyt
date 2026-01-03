package com.growlyt.module.enterprise.repository;

import com.growlyt.module.enterprise.entity.GdprRequest;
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
public interface GdprRequestRepository extends JpaRepository<GdprRequest, UUID> {

    Page<GdprRequest> findByOrganization_IdOrderByRequestedAtDesc(UUID organizationId, Pageable pageable);

    List<GdprRequest> findByOrganization_IdAndStatus(UUID organizationId, String status);

    Page<GdprRequest> findByOrganization_IdAndStatusOrderByRequestedAtDesc(UUID organizationId, String status, Pageable pageable);

    @Query("SELECT gr FROM GdprRequest gr WHERE gr.organization.id = :orgId AND gr.status = 'pending' AND gr.dueDate < :now")
    List<GdprRequest> findOverdueByOrganizationId(@Param("orgId") UUID organizationId, @Param("now") Instant now);

    List<GdprRequest> findBySubjectEmailIgnoreCase(String email);

    long countByOrganization_IdAndStatus(UUID organizationId, String status);

    @Query("SELECT COUNT(gr) FROM GdprRequest gr WHERE gr.organization.id = :orgId AND gr.status = 'pending'")
    long countPendingByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(gr) FROM GdprRequest gr WHERE gr.organization.id = :orgId AND gr.status = 'pending' AND gr.dueDate < :now")
    long countOverdueByOrganizationId(@Param("orgId") UUID organizationId, @Param("now") Instant now);

    boolean existsByOrganization_IdAndSubjectEmailAndStatusIn(UUID organizationId, String email, List<String> statuses);
}
