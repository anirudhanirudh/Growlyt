package com.growlyt.module.ads.repository;

import com.growlyt.module.ads.entity.AdSet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AdSetRepository extends JpaRepository<AdSet, UUID> {

    List<AdSet> findByCampaignId(UUID campaignId);

    Page<AdSet> findByCampaignId(UUID campaignId, Pageable pageable);

    Page<AdSet> findByOrganizationId(UUID organizationId, Pageable pageable);

    List<AdSet> findByCampaignIdAndStatus(UUID campaignId, String status);

    @Query("SELECT COUNT(a) FROM AdSet a WHERE a.campaign.id = :campaignId")
    long countByCampaignId(@Param("campaignId") UUID campaignId);

    @Query("SELECT COUNT(a) FROM AdSet a WHERE a.organization.id = :orgId")
    long countByOrganizationId(@Param("orgId") UUID organizationId);

    List<AdSet> findByAudienceId(UUID audienceId);

    // Methods for sync services
    @Query("SELECT a FROM AdSet a WHERE a.organization.id = :orgId AND a.platformAdsetId = :platformId")
    java.util.Optional<AdSet> findByOrganizationIdAndPlatformAdsetId(
        @Param("orgId") UUID organizationId,
        @Param("platformId") String platformAdsetId);
}
