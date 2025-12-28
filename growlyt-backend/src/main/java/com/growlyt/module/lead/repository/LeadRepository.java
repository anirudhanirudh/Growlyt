package com.growlyt.module.lead.repository;

import com.growlyt.module.lead.entity.Lead;
import com.growlyt.module.lead.entity.LeadStatus;
import com.growlyt.module.lead.entity.LeadTemperature;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Lead entity.
 */
@Repository
public interface LeadRepository extends JpaRepository<Lead, UUID>, JpaSpecificationExecutor<Lead> {

    /**
     * Find by organization and email.
     */
    Optional<Lead> findByOrganizationIdAndEmail(UUID organizationId, String email);

    /**
     * Find all leads by organization.
     */
    Page<Lead> findByOrganizationId(UUID organizationId, Pageable pageable);

    /**
     * Find all leads by organization (non-paginated).
     */
    List<Lead> findByOrganizationId(UUID organizationId);

    /**
     * Find leads by email (across all organizations).
     */
    List<Lead> findByEmail(String email);

    /**
     * Find by organization and temperature.
     */
    Page<Lead> findByOrganizationIdAndTemperature(UUID organizationId, LeadTemperature temperature, Pageable pageable);

    /**
     * Find by organization and status.
     */
    Page<Lead> findByOrganizationIdAndStatus(UUID organizationId, LeadStatus status, Pageable pageable);

    /**
     * Find unassigned leads.
     */
    Page<Lead> findByOrganizationIdAndAssignedToIsNull(UUID organizationId, Pageable pageable);

    /**
     * Find leads assigned to user.
     */
    Page<Lead> findByOrganizationIdAndAssignedTo(UUID organizationId, UUID assignedTo, Pageable pageable);

    /**
     * Count leads by organization.
     */
    long countByOrganizationId(UUID organizationId);

    /**
     * Count leads by organization and temperature.
     */
    long countByOrganizationIdAndTemperature(UUID organizationId, LeadTemperature temperature);

    /**
     * Count leads by organization and status.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, LeadStatus status);

    /**
     * Count new leads in date range.
     */
    @Query("SELECT COUNT(l) FROM Lead l WHERE l.organizationId = :orgId AND l.createdAt >= :startDate")
    long countNewLeadsAfter(@Param("orgId") UUID organizationId, @Param("startDate") Instant startDate);

    /**
     * Find leads needing nurture processing.
     */
    @Query("SELECT l FROM Lead l WHERE l.organizationId = :orgId " +
           "AND l.nurtureStatus = com.growlyt.module.lead.entity.NurtureStatus.ACTIVE " +
           "AND l.nurtureNextStepAt <= :now")
    List<Lead> findLeadsForNurtureProcessing(@Param("orgId") UUID organizationId, @Param("now") Instant now);

    /**
     * Find all leads for nurture processing (across all orgs).
     */
    @Query("SELECT l FROM Lead l WHERE l.nurtureStatus = com.growlyt.module.lead.entity.NurtureStatus.ACTIVE AND l.nurtureNextStepAt <= :now")
    List<Lead> findAllLeadsForNurtureProcessing(@Param("now") Instant now);

    /**
     * Search leads by name or email.
     */
    @Query("SELECT l FROM Lead l WHERE l.organizationId = :orgId " +
           "AND (LOWER(l.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(l.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(l.lastName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(l.company) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Lead> searchByOrganization(@Param("orgId") UUID organizationId, @Param("search") String search, Pageable pageable);

    /**
     * Find leads by tag.
     */
    @Query(value = "SELECT * FROM leads WHERE organization_id = :orgId AND :tag = ANY(tags)", nativeQuery = true)
    Page<Lead> findByOrganizationIdAndTag(@Param("orgId") UUID organizationId, @Param("tag") String tag, Pageable pageable);

    /**
     * Update lead score.
     */
    @Modifying
    @Query("UPDATE Lead l SET l.score = :score, l.temperature = :temperature, l.updatedAt = :now WHERE l.id = :leadId")
    void updateScore(@Param("leadId") UUID leadId, @Param("score") int score,
                     @Param("temperature") LeadTemperature temperature, @Param("now") Instant now);

    /**
     * Update lead status.
     */
    @Modifying
    @Query("UPDATE Lead l SET l.status = :status, l.statusChangedAt = :now, l.updatedAt = :now WHERE l.id = :leadId")
    void updateStatus(@Param("leadId") UUID leadId, @Param("status") LeadStatus status, @Param("now") Instant now);

    /**
     * Assign lead to user.
     */
    @Modifying
    @Query("UPDATE Lead l SET l.assignedTo = :userId, l.assignedAt = :now, l.updatedAt = :now WHERE l.id = :leadId")
    void assignToUser(@Param("leadId") UUID leadId, @Param("userId") UUID userId, @Param("now") Instant now);

    /**
     * Update last activity timestamp.
     */
    @Modifying
    @Query("UPDATE Lead l SET l.lastActivityAt = :now, l.updatedAt = :now WHERE l.id = :leadId")
    void updateLastActivity(@Param("leadId") UUID leadId, @Param("now") Instant now);

    /**
     * Check if email exists in organization.
     */
    boolean existsByOrganizationIdAndEmail(UUID organizationId, String email);

    /**
     * Find leads enrolled in sequence.
     */
    List<Lead> findByOrganizationIdAndNurtureSequenceId(UUID organizationId, UUID sequenceId);
}
