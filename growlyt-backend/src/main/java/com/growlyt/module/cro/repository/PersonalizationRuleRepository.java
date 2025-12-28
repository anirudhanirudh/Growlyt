package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.PersonalizationRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for PersonalizationRule entities.
 */
@Repository
public interface PersonalizationRuleRepository extends JpaRepository<PersonalizationRule, UUID> {

    Page<PersonalizationRule> findByOrganizationIdOrderByPriorityDesc(UUID organizationId, Pageable pageable);

    Page<PersonalizationRule> findByWebsiteIdOrderByPriorityDesc(UUID websiteId, Pageable pageable);

    List<PersonalizationRule> findByWebsiteIdAndIsEnabledTrueOrderByPriorityDesc(UUID websiteId);

    Optional<PersonalizationRule> findByIdAndOrganizationId(UUID id, UUID organizationId);

    @Query("SELECT r FROM PersonalizationRule r WHERE r.websiteId = :websiteId AND r.isEnabled = true " +
           "AND (r.startDate IS NULL OR r.startDate <= CURRENT_TIMESTAMP) " +
           "AND (r.endDate IS NULL OR r.endDate >= CURRENT_TIMESTAMP) " +
           "ORDER BY r.priority DESC")
    List<PersonalizationRule> findActiveRulesByWebsite(@Param("websiteId") UUID websiteId);

    long countByWebsiteIdAndIsEnabledTrue(UUID websiteId);
}
