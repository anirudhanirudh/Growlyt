package com.growlyt.module.enterprise.repository;

import com.growlyt.module.enterprise.entity.SsoConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SsoConfigurationRepository extends JpaRepository<SsoConfiguration, UUID> {

    Optional<SsoConfiguration> findByOrganization_Id(UUID organizationId);

    @Query("SELECT sso FROM SsoConfiguration sso WHERE sso.organization.id = :orgId AND sso.isEnabled = true")
    Optional<SsoConfiguration> findEnabledByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT sso FROM SsoConfiguration sso JOIN FETCH sso.organization WHERE sso.organization.slug = :slug AND sso.isEnabled = true")
    Optional<SsoConfiguration> findEnabledByOrganizationSlug(@Param("slug") String slug);

    boolean existsByOrganization_Id(UUID organizationId);

    @Query("SELECT sso.isEnforced FROM SsoConfiguration sso WHERE sso.organization.id = :orgId")
    Optional<Boolean> isEnforcedForOrganization(@Param("orgId") UUID organizationId);
}
