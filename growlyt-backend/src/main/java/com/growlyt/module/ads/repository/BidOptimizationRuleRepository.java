package com.growlyt.module.ads.repository;

import com.growlyt.module.ads.entity.BidOptimizationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BidOptimizationRuleRepository extends JpaRepository<BidOptimizationRule, UUID> {

    List<BidOptimizationRule> findByOrganizationId(UUID organizationId);

    List<BidOptimizationRule> findByOrganizationIdAndIsActiveTrue(UUID organizationId);

    List<BidOptimizationRule> findByCampaignId(UUID campaignId);

    List<BidOptimizationRule> findByCampaignIdAndIsActiveTrue(UUID campaignId);

    @Query("SELECT r FROM BidOptimizationRule r WHERE r.organization.id = :orgId " +
           "AND r.isActive = true AND (r.campaign IS NULL OR r.campaign.id = :campaignId)")
    List<BidOptimizationRule> findActiveRulesForCampaign(
        @Param("orgId") UUID organizationId,
        @Param("campaignId") UUID campaignId);

    @Query("SELECT r FROM BidOptimizationRule r WHERE r.organization.id = :orgId " +
           "AND r.isActive = true AND r.campaign IS NULL")
    List<BidOptimizationRule> findGlobalActiveRules(@Param("orgId") UUID organizationId);

    long countByOrganizationIdAndIsActiveTrue(UUID organizationId);
}
