package com.growlyt.module.ads.repository;

import com.growlyt.module.ads.entity.Ad;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AdRepository extends JpaRepository<Ad, UUID> {

    List<Ad> findByAdSetId(UUID adSetId);

    Page<Ad> findByAdSetId(UUID adSetId, Pageable pageable);

    Page<Ad> findByOrganizationId(UUID organizationId, Pageable pageable);

    List<Ad> findByAdSetIdAndStatus(UUID adSetId, String status);

    @Query("SELECT COUNT(a) FROM Ad a WHERE a.adSet.id = :adSetId")
    long countByAdSetId(@Param("adSetId") UUID adSetId);

    @Query("SELECT COUNT(a) FROM Ad a WHERE a.adSet.campaign.id = :campaignId")
    long countByCampaignId(@Param("campaignId") UUID campaignId);

    @Query("SELECT COUNT(a) FROM Ad a WHERE a.organization.id = :orgId")
    long countByOrganizationId(@Param("orgId") UUID organizationId);

    List<Ad> findByCreativeId(UUID creativeId);

    List<Ad> findTop10ByOrganizationIdOrderByClicksDesc(UUID organizationId);

    // Methods for sync services
    @Query("SELECT a FROM Ad a WHERE a.organization.id = :orgId AND a.platformAdId = :platformId")
    java.util.Optional<Ad> findByOrganizationIdAndPlatformAdId(
        @Param("orgId") UUID organizationId,
        @Param("platformId") String platformAdId);
}
