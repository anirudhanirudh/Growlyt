package com.growlyt.module.ads.repository;

import com.growlyt.module.ads.entity.AdAudience;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AdAudienceRepository extends JpaRepository<AdAudience, UUID> {

    Page<AdAudience> findByOrganizationId(UUID organizationId, Pageable pageable);

    Page<AdAudience> findByOrganizationIdAndAudienceType(UUID organizationId, String audienceType, Pageable pageable);

    List<AdAudience> findByOrganizationIdOrderByUseCountDesc(UUID organizationId);

    @Query("SELECT a FROM AdAudience a WHERE a.organization.id = :orgId " +
           "AND (:type IS NULL OR a.audienceType = :type) " +
           "AND (:search IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<AdAudience> findWithFilters(
        @Param("orgId") UUID organizationId,
        @Param("type") String type,
        @Param("search") String search,
        Pageable pageable);

    List<AdAudience> findTop5ByOrganizationIdOrderByUseCountDesc(UUID organizationId);

    @Query("SELECT a FROM AdAudience a WHERE a.sourceAudience.id = :audienceId")
    List<AdAudience> findLookalikesBySourceAudienceId(@Param("audienceId") UUID audienceId);

    long countByOrganizationId(UUID organizationId);

    // Methods for sync services - searches within the platformAudienceIds JSONB map
    @Query(value = "SELECT * FROM ad_audiences a WHERE a.organization_id = :orgId " +
           "AND a.platform_audience_ids @> jsonb_build_object(:platform, :platformId)",
           nativeQuery = true)
    java.util.Optional<AdAudience> findByOrganizationIdAndPlatformAudienceId(
        @Param("orgId") UUID organizationId,
        @Param("platform") String platform,
        @Param("platformId") String platformAudienceId);

    @Query("SELECT a FROM AdAudience a WHERE a.organization.id = :orgId AND a.name = :name")
    java.util.Optional<AdAudience> findByOrganizationIdAndName(
        @Param("orgId") UUID organizationId,
        @Param("name") String name);
}
