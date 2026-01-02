package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.AgencyWhiteLabelConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AgencyWhiteLabelConfig entity.
 */
@Repository
public interface AgencyWhiteLabelConfigRepository extends JpaRepository<AgencyWhiteLabelConfig, UUID> {

    Optional<AgencyWhiteLabelConfig> findByAgencyPartner_Id(UUID agencyPartnerId);

    Optional<AgencyWhiteLabelConfig> findByOrganization_Id(UUID organizationId);

    Optional<AgencyWhiteLabelConfig> findByCustomDomain(String customDomain);

    boolean existsByAgencyPartner_Id(UUID agencyPartnerId);

    boolean existsByCustomDomain(String customDomain);
}
