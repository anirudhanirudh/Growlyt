package com.growlyt.module.enterprise.repository;

import com.growlyt.module.enterprise.entity.SecuritySettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SecuritySettingsRepository extends JpaRepository<SecuritySettings, UUID> {

    Optional<SecuritySettings> findByOrganization_Id(UUID organizationId);

    boolean existsByOrganization_Id(UUID organizationId);

    @Query("SELECT ss.mfaRequired FROM SecuritySettings ss WHERE ss.organization.id = :orgId")
    Optional<Boolean> isMfaRequiredForOrganization(@Param("orgId") UUID organizationId);

    @Query("SELECT ss.ipWhitelistEnabled FROM SecuritySettings ss WHERE ss.organization.id = :orgId")
    Optional<Boolean> isIpWhitelistEnabledForOrganization(@Param("orgId") UUID organizationId);
}
