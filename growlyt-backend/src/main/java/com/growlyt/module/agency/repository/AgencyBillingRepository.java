package com.growlyt.module.agency.repository;

import com.growlyt.module.agency.entity.AgencyBilling;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AgencyBilling entities.
 */
@Repository
public interface AgencyBillingRepository extends JpaRepository<AgencyBilling, UUID> {

    /**
     * Find billing by agency and month.
     */
    Optional<AgencyBilling> findByAgencyIdAndBillingMonth(UUID agencyId, LocalDate billingMonth);

    /**
     * Find all billing records for an agency.
     */
    Page<AgencyBilling> findByAgencyIdOrderByBillingMonthDesc(UUID agencyId, Pageable pageable);

    /**
     * Find billing records by status.
     */
    List<AgencyBilling> findByStatus(String status);

    /**
     * Find overdue billing records.
     */
    @Query("SELECT b FROM AgencyBilling b WHERE b.status = 'pending' AND b.dueDate < :today")
    List<AgencyBilling> findOverdue(@Param("today") LocalDate today);

    /**
     * Find billing records for date range.
     */
    @Query("SELECT b FROM AgencyBilling b WHERE b.agency.id = :agencyId AND " +
           "b.billingMonth BETWEEN :startMonth AND :endMonth ORDER BY b.billingMonth DESC")
    List<AgencyBilling> findByAgencyIdAndDateRange(@Param("agencyId") UUID agencyId,
                                                    @Param("startMonth") LocalDate startMonth,
                                                    @Param("endMonth") LocalDate endMonth);

    /**
     * Calculate total wholesale amount for agency in year.
     */
    @Query("SELECT SUM(b.wholesaleAmount) FROM AgencyBilling b WHERE b.agency.id = :agencyId AND " +
           "YEAR(b.billingMonth) = :year AND b.status = 'paid'")
    java.math.BigDecimal sumWholesaleByAgencyAndYear(@Param("agencyId") UUID agencyId, @Param("year") int year);

    /**
     * Calculate total retail amount for agency in year.
     */
    @Query("SELECT SUM(b.retailAmount) FROM AgencyBilling b WHERE b.agency.id = :agencyId AND " +
           "YEAR(b.billingMonth) = :year AND b.status = 'paid'")
    java.math.BigDecimal sumRetailByAgencyAndYear(@Param("agencyId") UUID agencyId, @Param("year") int year);

    /**
     * Calculate total margin for agency in year.
     */
    @Query("SELECT SUM(b.marginAmount) FROM AgencyBilling b WHERE b.agency.id = :agencyId AND " +
           "YEAR(b.billingMonth) = :year AND b.status = 'paid'")
    java.math.BigDecimal sumMarginByAgencyAndYear(@Param("agencyId") UUID agencyId, @Param("year") int year);

    /**
     * Find last N billing records for agency.
     */
    @Query("SELECT b FROM AgencyBilling b WHERE b.agency.id = :agencyId ORDER BY b.billingMonth DESC")
    List<AgencyBilling> findLatestByAgencyId(@Param("agencyId") UUID agencyId, Pageable pageable);

    /**
     * Check if billing exists for month.
     */
    boolean existsByAgencyIdAndBillingMonth(UUID agencyId, LocalDate billingMonth);

    /**
     * Find billing with agency details.
     */
    @Query("SELECT b FROM AgencyBilling b JOIN FETCH b.agency WHERE b.id = :id")
    Optional<AgencyBilling> findByIdWithAgency(@Param("id") UUID id);
}
