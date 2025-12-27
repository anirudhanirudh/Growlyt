package com.growlyt.module.lead.repository;

import com.growlyt.module.lead.entity.LeadScoringRule;
import com.growlyt.module.lead.entity.ScoringCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for LeadScoringRule entity.
 */
@Repository
public interface LeadScoringRuleRepository extends JpaRepository<LeadScoringRule, UUID> {

    /**
     * Find active rules for organization (including defaults).
     */
    @Query("SELECT r FROM LeadScoringRule r WHERE (r.organizationId = :orgId OR r.organizationId IS NULL) " +
           "AND r.isActive = true ORDER BY r.category, r.name")
    List<LeadScoringRule> findActiveRulesForOrganization(@Param("orgId") UUID organizationId);

    /**
     * Find organization-specific rules.
     */
    List<LeadScoringRule> findByOrganizationIdOrderByName(UUID organizationId);

    /**
     * Find by organization and rule type.
     */
    List<LeadScoringRule> findByOrganizationIdAndRuleType(UUID organizationId, String ruleType);

    /**
     * Find default rules.
     */
    List<LeadScoringRule> findByOrganizationIdIsNullAndIsActiveTrue();

    /**
     * Find by category.
     */
    @Query("SELECT r FROM LeadScoringRule r WHERE (r.organizationId = :orgId OR r.organizationId IS NULL) " +
           "AND r.category = :category AND r.isActive = true")
    List<LeadScoringRule> findByOrganizationAndCategory(@Param("orgId") UUID organizationId,
                                                        @Param("category") ScoringCategory category);

    /**
     * Find active rules by type.
     */
    @Query("SELECT r FROM LeadScoringRule r WHERE (r.organizationId = :orgId OR r.organizationId IS NULL) " +
           "AND r.ruleType = :ruleType AND r.isActive = true")
    List<LeadScoringRule> findActiveByOrganizationAndType(@Param("orgId") UUID organizationId,
                                                          @Param("ruleType") String ruleType);
}
