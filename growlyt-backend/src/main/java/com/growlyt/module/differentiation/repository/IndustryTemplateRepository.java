package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.IndustryTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for IndustryTemplate entity.
 */
@Repository
public interface IndustryTemplateRepository extends JpaRepository<IndustryTemplate, UUID> {

    List<IndustryTemplate> findByIndustry_IdAndIsActiveTrue(UUID industryId);

    Page<IndustryTemplate> findByIndustry_IdAndIsActiveTrue(UUID industryId, Pageable pageable);

    List<IndustryTemplate> findByIndustry_IdAndTemplateTypeAndIsActiveTrue(UUID industryId, String templateType);

    List<IndustryTemplate> findByIndustry_IdAndIsFeaturedTrueAndIsActiveTrue(UUID industryId);

    @Query("SELECT it FROM IndustryTemplate it WHERE it.industry.id = :industryId AND it.isActive = true " +
           "ORDER BY it.usageCount DESC")
    List<IndustryTemplate> findPopularByIndustryId(UUID industryId, Pageable pageable);

    @Query("SELECT it FROM IndustryTemplate it WHERE it.industry.id = :industryId AND it.isActive = true " +
           "AND (LOWER(it.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(it.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<IndustryTemplate> searchByIndustryId(UUID industryId, String search, Pageable pageable);

    @Modifying
    @Query("UPDATE IndustryTemplate it SET it.usageCount = it.usageCount + 1 WHERE it.id = :id")
    void incrementUsageCount(UUID id);

    long countByIndustry_Id(UUID industryId);
}
