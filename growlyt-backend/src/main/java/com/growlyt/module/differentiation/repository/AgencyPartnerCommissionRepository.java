package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.AgencyPartnerCommission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AgencyPartnerCommission entity.
 */
@Repository
public interface AgencyPartnerCommissionRepository extends JpaRepository<AgencyPartnerCommission, UUID> {

    List<AgencyPartnerCommission> findByAgencyPartner_IdOrderByPeriodStartDesc(UUID agencyPartnerId);

    Page<AgencyPartnerCommission> findByAgencyPartner_IdOrderByPeriodStartDesc(UUID agencyPartnerId, Pageable pageable);

    Optional<AgencyPartnerCommission> findByAgencyPartner_IdAndPeriodStart(UUID agencyPartnerId, LocalDate periodStart);

    List<AgencyPartnerCommission> findByAgencyPartner_IdAndStatus(UUID agencyPartnerId, AgencyPartnerCommission.Status status);

    @Query("SELECT SUM(apc.netPayout) FROM AgencyPartnerCommission apc " +
           "WHERE apc.agencyPartner.id = :agencyPartnerId AND apc.status = 'PAID'")
    BigDecimal sumPaidByAgencyPartner(UUID agencyPartnerId);

    @Query("SELECT SUM(apc.netPayout) FROM AgencyPartnerCommission apc " +
           "WHERE apc.agencyPartner.id = :agencyPartnerId AND apc.status = 'PENDING'")
    BigDecimal sumPendingByAgencyPartner(UUID agencyPartnerId);

    @Query("SELECT apc FROM AgencyPartnerCommission apc WHERE apc.status = 'PENDING' " +
           "ORDER BY apc.periodStart ASC")
    List<AgencyPartnerCommission> findAllPendingPayouts();
}
