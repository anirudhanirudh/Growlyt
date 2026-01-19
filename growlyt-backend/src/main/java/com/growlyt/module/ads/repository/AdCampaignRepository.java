package com.growlyt.module.ads.repository;

import com.growlyt.module.ads.entity.AdCampaign;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface AdCampaignRepository extends JpaRepository<AdCampaign, UUID> {

    Page<AdCampaign> findByOrganizationId(UUID organizationId, Pageable pageable);

    Page<AdCampaign> findByOrganizationIdAndStatus(UUID organizationId, String status, Pageable pageable);

    Page<AdCampaign> findByOrganizationIdAndPlatform(UUID organizationId, String platform, Pageable pageable);

    List<AdCampaign> findByOrganizationIdAndStatusIn(UUID organizationId, List<String> statuses);

    @Query("SELECT c FROM AdCampaign c WHERE c.organization.id = :orgId " +
           "AND (:status IS NULL OR c.status = :status) " +
           "AND (:platform IS NULL OR c.platform = :platform) " +
           "AND (:search IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<AdCampaign> findWithFilters(
        @Param("orgId") UUID organizationId,
        @Param("status") String status,
        @Param("platform") String platform,
        @Param("search") String search,
        Pageable pageable);

    @Query("SELECT COUNT(c) FROM AdCampaign c WHERE c.organization.id = :orgId AND c.status = :status")
    long countByOrganizationIdAndStatus(@Param("orgId") UUID organizationId, @Param("status") String status);

    @Query("SELECT SUM(c.totalSpend) FROM AdCampaign c WHERE c.organization.id = :orgId")
    BigDecimal sumTotalSpendByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT SUM(c.totalImpressions) FROM AdCampaign c WHERE c.organization.id = :orgId")
    Long sumTotalImpressionsByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT SUM(c.totalClicks) FROM AdCampaign c WHERE c.organization.id = :orgId")
    Long sumTotalClicksByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT SUM(c.totalConversions) FROM AdCampaign c WHERE c.organization.id = :orgId")
    BigDecimal sumTotalConversionsByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT SUM(c.totalRevenue) FROM AdCampaign c WHERE c.organization.id = :orgId")
    BigDecimal sumTotalRevenueByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT c.platform, COUNT(c), SUM(c.totalSpend), SUM(c.totalConversions) " +
           "FROM AdCampaign c WHERE c.organization.id = :orgId GROUP BY c.platform")
    List<Object[]> getStatsByPlatform(@Param("orgId") UUID organizationId);

    List<AdCampaign> findTop10ByOrganizationIdOrderByTotalSpendDesc(UUID organizationId);

    // Methods for sync services
    @Query("SELECT c FROM AdCampaign c WHERE c.connection.id = :connectionId AND c.platformCampaignId = :platformId")
    java.util.Optional<AdCampaign> findByConnectionIdAndPlatformCampaignId(
        @Param("connectionId") UUID connectionId,
        @Param("platformId") String platformCampaignId);

    List<AdCampaign> findByConnectionId(UUID connectionId);
}
