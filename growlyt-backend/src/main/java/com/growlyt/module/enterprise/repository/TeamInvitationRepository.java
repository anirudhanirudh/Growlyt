package com.growlyt.module.enterprise.repository;

import com.growlyt.module.enterprise.entity.TeamInvitation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TeamInvitationRepository extends JpaRepository<TeamInvitation, UUID> {

    List<TeamInvitation> findByOrganization_IdAndStatus(UUID organizationId, String status);

    @Query("SELECT ti FROM TeamInvitation ti WHERE ti.organization.id = :orgId AND ti.status = 'pending' AND ti.expiresAt > :now")
    List<TeamInvitation> findPendingByOrganizationId(@Param("orgId") UUID organizationId, @Param("now") Instant now);

    Page<TeamInvitation> findByOrganization_Id(UUID organizationId, Pageable pageable);

    Optional<TeamInvitation> findByToken(String token);

    Optional<TeamInvitation> findByOrganization_IdAndEmail(UUID organizationId, String email);

    boolean existsByOrganization_IdAndEmailAndStatus(UUID organizationId, String email, String status);

    @Modifying
    @Query("DELETE FROM TeamInvitation ti WHERE ti.organization.id = :orgId AND ti.email = :email")
    void deleteByOrganizationIdAndEmail(@Param("orgId") UUID organizationId, @Param("email") String email);

    @Modifying
    @Query("UPDATE TeamInvitation ti SET ti.status = 'expired' WHERE ti.expiresAt < :now AND ti.status = 'pending'")
    int markExpiredInvitations(@Param("now") Instant now);

    long countByOrganization_IdAndStatus(UUID organizationId, String status);

    @Query("SELECT COUNT(ti) FROM TeamInvitation ti WHERE ti.organization.id = :orgId AND ti.status = 'pending' AND ti.expiresAt > :now")
    long countPendingByOrganizationId(@Param("orgId") UUID organizationId, @Param("now") Instant now);
}
