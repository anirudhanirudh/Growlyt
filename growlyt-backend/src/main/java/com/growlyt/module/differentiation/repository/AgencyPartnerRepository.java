package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.AgencyPartner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AgencyPartner entity.
 */
@Repository
public interface AgencyPartnerRepository extends JpaRepository<AgencyPartner, UUID> {

    Optional<AgencyPartner> findByEmail(String email);

    Optional<AgencyPartner> findByUser_Id(UUID userId);

    boolean existsByEmail(String email);

    Page<AgencyPartner> findByStatus(AgencyPartner.Status status, Pageable pageable);

    @Query("SELECT ap FROM AgencyPartner ap WHERE ap.status = 'PENDING' ORDER BY ap.createdAt ASC")
    List<AgencyPartner> findPendingApplications();

    @Query("SELECT ap FROM AgencyPartner ap WHERE ap.status IN ('APPROVED', 'ACTIVE') " +
           "AND ap.totalClients < ap.maxClients ORDER BY ap.tier DESC, ap.totalRevenueGenerated DESC")
    List<AgencyPartner> findActiveWithCapacity();

    @Query("SELECT ap FROM AgencyPartner ap WHERE ap.tier = :tier AND ap.status = 'ACTIVE'")
    List<AgencyPartner> findByTierAndActive(AgencyPartner.Tier tier);

    long countByStatus(AgencyPartner.Status status);
}
