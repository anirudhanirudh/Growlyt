package com.growlyt.module.sales.repository;

import com.growlyt.module.sales.entity.VoiceAgent;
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
 * Repository for VoiceAgent entity.
 */
@Repository
public interface VoiceAgentRepository extends JpaRepository<VoiceAgent, UUID> {

    Page<VoiceAgent> findByOrganizationId(UUID organizationId, Pageable pageable);

    List<VoiceAgent> findByOrganizationIdAndIsActiveTrue(UUID organizationId);

    Optional<VoiceAgent> findByIdAndOrganizationId(UUID id, UUID organizationId);

    @Query("SELECT v FROM VoiceAgent v WHERE v.organization.id = :orgId AND v.isActive = true " +
            "ORDER BY v.meetingsBooked DESC")
    List<VoiceAgent> findActiveAgentsByPerformance(@Param("orgId") UUID organizationId);

    @Query("SELECT v FROM VoiceAgent v WHERE v.organization.id = :orgId " +
            "AND v.voiceProvider = :provider AND v.isActive = true")
    List<VoiceAgent> findByProviderAndActive(
            @Param("orgId") UUID organizationId,
            @Param("provider") String provider);

    @Query("SELECT COUNT(v) FROM VoiceAgent v WHERE v.organization.id = :orgId AND v.isActive = true")
    long countActiveAgents(@Param("orgId") UUID organizationId);
}
