package com.growlyt.module.distribution.repository;

import com.growlyt.module.distribution.entity.Newsletter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Newsletter entity.
 */
@Repository
public interface NewsletterRepository extends JpaRepository<Newsletter, UUID> {

    Page<Newsletter> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<Newsletter> findByOrganizationIdAndId(UUID organizationId, UUID id);

    Page<Newsletter> findByOrganizationIdAndStatus(UUID organizationId, String status, Pageable pageable);

    @Query("SELECT n FROM Newsletter n WHERE n.status = 'scheduled' AND n.scheduledAt <= :now ORDER BY n.scheduledAt ASC")
    List<Newsletter> findNewslettersDueForSending(@Param("now") Instant now);

    @Query("SELECT n FROM Newsletter n WHERE n.organizationId = :orgId AND n.status = 'sent' ORDER BY n.sentAt DESC")
    List<Newsletter> findRecentSentNewsletters(@Param("orgId") UUID organizationId, Pageable pageable);

    @Query("SELECT COUNT(n) FROM Newsletter n WHERE n.organizationId = :orgId AND n.status = 'sent' AND n.sentAt >= :since")
    long countSentSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    List<Newsletter> findByEmailIntegrationId(UUID integrationId);

    void deleteByOrganizationIdAndId(UUID organizationId, UUID id);
}
