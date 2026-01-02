package com.growlyt.module.agency.repository;

import com.growlyt.module.agency.entity.TemplateApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for TemplateApplication entities.
 */
@Repository
public interface TemplateApplicationRepository extends JpaRepository<TemplateApplication, UUID> {

    /**
     * Find applications by template.
     */
    Page<TemplateApplication> findByTemplateId(UUID templateId, Pageable pageable);

    /**
     * Find applications by client.
     */
    Page<TemplateApplication> findByClientId(UUID clientId, Pageable pageable);

    /**
     * Find all applications for a client.
     */
    List<TemplateApplication> findByClientId(UUID clientId);

    /**
     * Find latest application of a template to a client.
     */
    Optional<TemplateApplication> findTopByTemplateIdAndClientIdOrderByAppliedAtDesc(UUID templateId, UUID clientId);

    /**
     * Check if template was applied to client.
     */
    boolean existsByTemplateIdAndClientId(UUID templateId, UUID clientId);

    /**
     * Count applications for a template.
     */
    long countByTemplateId(UUID templateId);

    /**
     * Count successful applications for a template.
     */
    long countByTemplateIdAndStatus(UUID templateId, String status);

    /**
     * Find applications in date range.
     */
    @Query("SELECT a FROM TemplateApplication a WHERE a.template.agency.id = :agencyId AND " +
           "a.appliedAt BETWEEN :start AND :end ORDER BY a.appliedAt DESC")
    List<TemplateApplication> findByAgencyIdAndDateRange(@Param("agencyId") UUID agencyId,
                                                          @Param("start") Instant start,
                                                          @Param("end") Instant end);

    /**
     * Find recent applications for agency.
     */
    @Query("SELECT a FROM TemplateApplication a JOIN FETCH a.template JOIN FETCH a.client " +
           "WHERE a.template.agency.id = :agencyId ORDER BY a.appliedAt DESC")
    List<TemplateApplication> findRecentByAgencyId(@Param("agencyId") UUID agencyId, Pageable pageable);

    /**
     * Find application with template and client details.
     */
    @Query("SELECT a FROM TemplateApplication a JOIN FETCH a.template JOIN FETCH a.client WHERE a.id = :id")
    Optional<TemplateApplication> findByIdWithDetails(@Param("id") UUID id);
}
