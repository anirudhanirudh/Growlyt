package com.growlyt.module.agency.repository;

import com.growlyt.module.agency.entity.WhiteLabelSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for WhiteLabelSettings entities.
 */
@Repository
public interface WhiteLabelSettingsRepository extends JpaRepository<WhiteLabelSettings, UUID> {

    /**
     * Find settings by agency ID.
     */
    Optional<WhiteLabelSettings> findByAgencyId(UUID agencyId);

    /**
     * Find settings by custom domain.
     */
    Optional<WhiteLabelSettings> findByCustomDomain(String customDomain);

    /**
     * Check if custom domain is already in use.
     */
    boolean existsByCustomDomain(String customDomain);

    /**
     * Check if email domain is already in use.
     */
    boolean existsByEmailFromDomain(String emailFromDomain);

    /**
     * Find settings with agency details.
     */
    @Query("SELECT w FROM WhiteLabelSettings w JOIN FETCH w.agency WHERE w.id = :id")
    Optional<WhiteLabelSettings> findByIdWithAgency(@Param("id") UUID id);

    /**
     * Find settings by agency ID with agency details.
     */
    @Query("SELECT w FROM WhiteLabelSettings w JOIN FETCH w.agency WHERE w.agency.id = :agencyId")
    Optional<WhiteLabelSettings> findByAgencyIdWithAgency(@Param("agencyId") UUID agencyId);

    /**
     * Find all settings with unverified custom domains.
     */
    @Query("SELECT w FROM WhiteLabelSettings w WHERE w.customDomain IS NOT NULL AND w.customDomainVerified = false")
    java.util.List<WhiteLabelSettings> findUnverifiedCustomDomains();

    /**
     * Find all settings with unverified email domains.
     */
    @Query("SELECT w FROM WhiteLabelSettings w WHERE w.emailFromDomain IS NOT NULL AND w.emailFromDomainVerified = false")
    java.util.List<WhiteLabelSettings> findUnverifiedEmailDomains();
}
