package com.growlyt.module.video.repository;

import com.growlyt.module.video.entity.VideoTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VideoTemplateRepository extends JpaRepository<VideoTemplate, UUID> {

    /**
     * Find all templates for organization (including stock).
     */
    @Query("SELECT t FROM VideoTemplate t WHERE (t.organization.id = :orgId OR t.isStock = true) " +
            "AND t.isActive = true ORDER BY t.isStock ASC, t.useCount DESC")
    List<VideoTemplate> findByOrganizationIdOrStock(@Param("orgId") UUID organizationId);

    /**
     * Find stock templates only.
     */
    @Query("SELECT t FROM VideoTemplate t WHERE t.isStock = true AND t.isActive = true ORDER BY t.useCount DESC")
    List<VideoTemplate> findStockTemplates();

    /**
     * Find template by ID for organization.
     */
    @Query("SELECT t FROM VideoTemplate t WHERE t.id = :id AND (t.organization.id = :orgId OR t.isStock = true)")
    Optional<VideoTemplate> findByIdForOrganization(@Param("id") UUID id, @Param("orgId") UUID organizationId);

    /**
     * Find templates by video type.
     */
    @Query("SELECT t FROM VideoTemplate t WHERE t.videoType = :videoType " +
            "AND (t.organization.id = :orgId OR t.isStock = true) AND t.isActive = true")
    List<VideoTemplate> findByVideoTypeForOrganization(
            @Param("videoType") String videoType,
            @Param("orgId") UUID organizationId);

    /**
     * Find templates by format.
     */
    @Query("SELECT t FROM VideoTemplate t WHERE t.videoFormat = :format " +
            "AND (t.organization.id = :orgId OR t.isStock = true) AND t.isActive = true")
    List<VideoTemplate> findByFormatForOrganization(
            @Param("format") String format,
            @Param("orgId") UUID organizationId);
}
