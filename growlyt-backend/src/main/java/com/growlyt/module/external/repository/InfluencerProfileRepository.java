package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.InfluencerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for InfluencerProfile entity.
 */
@Repository
public interface InfluencerProfileRepository extends JpaRepository<InfluencerProfile, UUID> {

    Optional<InfluencerProfile> findByOrganizationIdAndId(UUID organizationId, UUID id);

    Optional<InfluencerProfile> findByOrganizationIdAndUserId(UUID organizationId, UUID userId);

    List<InfluencerProfile> findByOrganizationId(UUID organizationId);

    boolean existsByOrganizationIdAndUserId(UUID organizationId, UUID userId);

    @Query("SELECT ip FROM InfluencerProfile ip WHERE ip.organizationId = :organizationId AND ip.niche = :niche")
    List<InfluencerProfile> findByOrganizationIdAndNiche(
            @Param("organizationId") UUID organizationId,
            @Param("niche") String niche);

    @Query("SELECT ip FROM InfluencerProfile ip WHERE ip.organizationId = :organizationId " +
            "ORDER BY ip.totalFollowers DESC")
    List<InfluencerProfile> findByOrganizationIdOrderByFollowersDesc(@Param("organizationId") UUID organizationId);
}
