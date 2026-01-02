package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.AgencyPartnerClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AgencyPartnerClient entity.
 */
@Repository
public interface AgencyPartnerClientRepository extends JpaRepository<AgencyPartnerClient, UUID> {

    List<AgencyPartnerClient> findByAgencyPartner_Id(UUID agencyPartnerId);

    Page<AgencyPartnerClient> findByAgencyPartner_Id(UUID agencyPartnerId, Pageable pageable);

    Optional<AgencyPartnerClient> findByAgencyPartner_IdAndOrganization_Id(UUID agencyPartnerId, UUID organizationId);

    boolean existsByAgencyPartner_IdAndOrganization_Id(UUID agencyPartnerId, UUID organizationId);

    List<AgencyPartnerClient> findByAgencyPartner_IdAndStatus(UUID agencyPartnerId, AgencyPartnerClient.Status status);

    @Query("SELECT SUM(apc.monthlyRevenue) FROM AgencyPartnerClient apc " +
           "WHERE apc.agencyPartner.id = :agencyPartnerId AND apc.status = 'ACTIVE'")
    BigDecimal sumMonthlyRevenueByAgencyPartner(UUID agencyPartnerId);

    @Query("SELECT COUNT(apc) FROM AgencyPartnerClient apc " +
           "WHERE apc.agencyPartner.id = :agencyPartnerId AND apc.status = 'ACTIVE'")
    long countActiveByAgencyPartner(UUID agencyPartnerId);

    @Query("SELECT apc FROM AgencyPartnerClient apc WHERE apc.organization.id = :organizationId")
    Optional<AgencyPartnerClient> findByOrganizationId(UUID organizationId);
}
