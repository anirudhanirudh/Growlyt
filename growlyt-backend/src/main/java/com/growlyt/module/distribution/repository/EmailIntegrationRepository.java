package com.growlyt.module.distribution.repository;

import com.growlyt.module.distribution.entity.EmailIntegration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for EmailIntegration entity.
 */
@Repository
public interface EmailIntegrationRepository extends JpaRepository<EmailIntegration, UUID> {

    List<EmailIntegration> findByOrganizationId(UUID organizationId);

    List<EmailIntegration> findByOrganizationIdAndIsActiveTrue(UUID organizationId);

    Optional<EmailIntegration> findByOrganizationIdAndId(UUID organizationId, UUID id);

    Optional<EmailIntegration> findByOrganizationIdAndPlatform(UUID organizationId, String platform);

    boolean existsByOrganizationIdAndPlatform(UUID organizationId, String platform);

    void deleteByOrganizationIdAndId(UUID organizationId, UUID id);
}
