package com.growlyt.module.sales.repository;

import com.growlyt.module.sales.entity.SalesCompliance;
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
 * Repository for SalesCompliance entity.
 */
@Repository
public interface SalesComplianceRepository extends JpaRepository<SalesCompliance, UUID> {

    Page<SalesCompliance> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<SalesCompliance> findByIdAndOrganizationId(UUID id, UUID organizationId);

    Optional<SalesCompliance> findByOrganizationIdAndPhone(UUID organizationId, String phone);

    Optional<SalesCompliance> findByOrganizationIdAndEmail(UUID organizationId, String email);

    @Query("SELECT c FROM SalesCompliance c WHERE c.organization.id = :orgId " +
            "AND (c.phone = :phone OR c.email = :email)")
    Optional<SalesCompliance> findByPhoneOrEmail(
            @Param("orgId") UUID organizationId,
            @Param("phone") String phone,
            @Param("email") String email);

    @Query("SELECT c FROM SalesCompliance c WHERE c.organization.id = :orgId AND c.dncPhone = true")
    Page<SalesCompliance> findPhoneDncList(@Param("orgId") UUID organizationId, Pageable pageable);

    @Query("SELECT c FROM SalesCompliance c WHERE c.organization.id = :orgId AND c.dncEmail = true")
    Page<SalesCompliance> findEmailDncList(@Param("orgId") UUID organizationId, Pageable pageable);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM SalesCompliance c " +
            "WHERE c.organization.id = :orgId AND c.phone = :phone AND c.dncPhone = true")
    boolean isPhoneOnDnc(@Param("orgId") UUID organizationId, @Param("phone") String phone);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM SalesCompliance c " +
            "WHERE c.organization.id = :orgId AND c.email = :email AND c.dncEmail = true")
    boolean isEmailOnDnc(@Param("orgId") UUID organizationId, @Param("email") String email);

    @Query("SELECT COUNT(c) FROM SalesCompliance c WHERE c.organization.id = :orgId AND c.dncPhone = true")
    long countPhoneDnc(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(c) FROM SalesCompliance c WHERE c.organization.id = :orgId AND c.dncEmail = true")
    long countEmailDnc(@Param("orgId") UUID organizationId);
}
