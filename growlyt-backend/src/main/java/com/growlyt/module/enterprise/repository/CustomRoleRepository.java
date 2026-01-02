package com.growlyt.module.enterprise.repository;

import com.growlyt.module.enterprise.entity.CustomRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomRoleRepository extends JpaRepository<CustomRole, UUID> {

    List<CustomRole> findByOrganization_IdAndIsActiveTrue(UUID organizationId);

    List<CustomRole> findByOrganization_Id(UUID organizationId);

    Optional<CustomRole> findByOrganization_IdAndName(UUID organizationId, String name);

    boolean existsByOrganization_IdAndName(UUID organizationId, String name);

    @Query("SELECT cr FROM CustomRole cr LEFT JOIN FETCH cr.permissions WHERE cr.id = :id")
    Optional<CustomRole> findByIdWithPermissions(@Param("id") UUID id);

    @Query("SELECT cr FROM CustomRole cr LEFT JOIN FETCH cr.permissions WHERE cr.organization.id = :orgId AND cr.isActive = true")
    List<CustomRole> findByOrganizationIdWithPermissions(@Param("orgId") UUID organizationId);

    long countByOrganization_Id(UUID organizationId);
}
