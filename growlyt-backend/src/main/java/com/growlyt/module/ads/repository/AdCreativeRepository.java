package com.growlyt.module.ads.repository;

import com.growlyt.module.ads.entity.AdCreative;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AdCreativeRepository extends JpaRepository<AdCreative, UUID> {

    Page<AdCreative> findByOrganizationId(UUID organizationId, Pageable pageable);

    Page<AdCreative> findByOrganizationIdAndCreativeType(UUID organizationId, String creativeType, Pageable pageable);

    @Query("SELECT c FROM AdCreative c WHERE c.organization.id = :orgId " +
           "AND (:type IS NULL OR c.creativeType = :type) " +
           "AND (:search IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<AdCreative> findWithFilters(
        @Param("orgId") UUID organizationId,
        @Param("type") String type,
        @Param("search") String search,
        Pageable pageable);

    List<AdCreative> findByOrganizationIdAndAiGeneratedTrue(UUID organizationId);

    List<AdCreative> findBySourceArticleId(UUID articleId);

    List<AdCreative> findTop10ByOrganizationIdOrderByPerformanceScoreDesc(UUID organizationId);

    long countByOrganizationId(UUID organizationId);

    long countByOrganizationIdAndAiGeneratedTrue(UUID organizationId);
}
