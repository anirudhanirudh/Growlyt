package com.growlyt.module.agency.repository;

import com.growlyt.module.agency.entity.AgencyTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AgencyTemplate entities.
 */
@Repository
public interface AgencyTemplateRepository extends JpaRepository<AgencyTemplate, UUID> {

    /**
     * Find all templates for an agency.
     */
    Page<AgencyTemplate> findByAgencyId(UUID agencyId, Pageable pageable);

    /**
     * Find all templates for an agency (unpaged).
     */
    List<AgencyTemplate> findByAgencyId(UUID agencyId);

    /**
     * Find templates by type.
     */
    Page<AgencyTemplate> findByAgencyIdAndTemplateType(UUID agencyId, String templateType, Pageable pageable);

    /**
     * Find templates by industry.
     */
    Page<AgencyTemplate> findByAgencyIdAndIndustry(UUID agencyId, String industry, Pageable pageable);

    /**
     * Find public templates.
     */
    Page<AgencyTemplate> findByIsPublicTrue(Pageable pageable);

    /**
     * Find public templates by type.
     */
    Page<AgencyTemplate> findByIsPublicTrueAndTemplateType(String templateType, Pageable pageable);

    /**
     * Find template with agency details.
     */
    @Query("SELECT t FROM AgencyTemplate t JOIN FETCH t.agency WHERE t.id = :id")
    Optional<AgencyTemplate> findByIdWithAgency(@Param("id") UUID id);

    /**
     * Check if template name exists for agency.
     */
    boolean existsByAgencyIdAndName(UUID agencyId, String name);

    /**
     * Increment usage count.
     */
    @Modifying
    @Query("UPDATE AgencyTemplate t SET t.usageCount = t.usageCount + 1 WHERE t.id = :id")
    void incrementUsageCount(@Param("id") UUID id);

    /**
     * Search templates by name or description.
     */
    @Query("SELECT t FROM AgencyTemplate t WHERE t.agency.id = :agencyId AND " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<AgencyTemplate> searchByNameOrDescription(@Param("agencyId") UUID agencyId,
                                                    @Param("search") String search,
                                                    Pageable pageable);

    /**
     * Find most used templates for agency.
     */
    @Query("SELECT t FROM AgencyTemplate t WHERE t.agency.id = :agencyId ORDER BY t.usageCount DESC")
    List<AgencyTemplate> findMostUsed(@Param("agencyId") UUID agencyId, Pageable pageable);

    /**
     * Find templates by type for agency (unpaged).
     */
    List<AgencyTemplate> findByAgencyIdAndTemplateType(UUID agencyId, String templateType);

    /**
     * Count templates by type for agency.
     */
    @Query("SELECT t.templateType, COUNT(t) FROM AgencyTemplate t WHERE t.agency.id = :agencyId GROUP BY t.templateType")
    List<Object[]> countByType(@Param("agencyId") UUID agencyId);
}
