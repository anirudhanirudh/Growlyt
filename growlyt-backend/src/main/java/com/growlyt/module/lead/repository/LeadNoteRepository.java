package com.growlyt.module.lead.repository;

import com.growlyt.module.lead.entity.LeadNote;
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
 * Repository for LeadNote entity.
 */
@Repository
public interface LeadNoteRepository extends JpaRepository<LeadNote, UUID> {

    /**
     * Find by lead.
     */
    Page<LeadNote> findByLeadIdOrderByCreatedAtDesc(UUID leadId, Pageable pageable);

    /**
     * Find all by lead.
     */
    List<LeadNote> findByLeadIdOrderByCreatedAtDesc(UUID leadId);

    /**
     * Find public notes by lead.
     */
    List<LeadNote> findByLeadIdAndIsPrivateFalseOrderByCreatedAtDesc(UUID leadId);

    /**
     * Find notes by lead visible to user (public + own private).
     */
    @Query("SELECT n FROM LeadNote n WHERE n.leadId = :leadId AND (n.isPrivate = false OR n.userId = :userId) ORDER BY n.createdAt DESC")
    List<LeadNote> findVisibleByLeadAndUser(@Param("leadId") UUID leadId, @Param("userId") UUID userId);

    /**
     * Find by ID and organization.
     */
    Optional<LeadNote> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Count notes by lead.
     */
    long countByLeadId(UUID leadId);

    /**
     * Find notes where user is mentioned.
     */
    @Query(value = "SELECT * FROM lead_notes WHERE :userId = ANY(mentioned_user_ids) ORDER BY created_at DESC", nativeQuery = true)
    List<LeadNote> findByMentionedUserId(@Param("userId") UUID userId);
}
