package com.growlyt.module.lead.repository;

import com.growlyt.module.lead.entity.LeadActivity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for LeadActivity entity.
 */
@Repository
public interface LeadActivityRepository extends JpaRepository<LeadActivity, UUID> {

    /**
     * Find activities by lead.
     */
    Page<LeadActivity> findByLeadIdOrderByCreatedAtDesc(UUID leadId, Pageable pageable);

    /**
     * Find activities by lead.
     */
    List<LeadActivity> findByLeadIdOrderByCreatedAtDesc(UUID leadId);

    /**
     * Find activities by lead and type.
     */
    List<LeadActivity> findByLeadIdAndActivityTypeOrderByCreatedAtDesc(UUID leadId, String activityType);

    /**
     * Find recent activities for lead.
     */
    List<LeadActivity> findTop10ByLeadIdOrderByCreatedAtDesc(UUID leadId);

    /**
     * Count activities by lead and type.
     */
    long countByLeadIdAndActivityType(UUID leadId, String activityType);

    /**
     * Count page views for lead.
     */
    @Query("SELECT COUNT(a) FROM LeadActivity a WHERE a.leadId = :leadId AND a.activityType = 'PAGE_VIEW'")
    long countPageViews(@Param("leadId") UUID leadId);

    /**
     * Count form submissions for lead.
     */
    @Query("SELECT COUNT(a) FROM LeadActivity a WHERE a.leadId = :leadId AND a.activityType = 'FORM_SUBMIT'")
    long countFormSubmissions(@Param("leadId") UUID leadId);

    /**
     * Count email opens for lead.
     */
    @Query("SELECT COUNT(a) FROM LeadActivity a WHERE a.leadId = :leadId AND a.activityType = 'EMAIL_OPEN'")
    long countEmailOpens(@Param("leadId") UUID leadId);

    /**
     * Count email clicks for lead.
     */
    @Query("SELECT COUNT(a) FROM LeadActivity a WHERE a.leadId = :leadId AND a.activityType = 'EMAIL_CLICK'")
    long countEmailClicks(@Param("leadId") UUID leadId);

    /**
     * Find activities in date range.
     */
    List<LeadActivity> findByLeadIdAndCreatedAtBetween(UUID leadId, Instant start, Instant end);

    /**
     * Find by organization.
     */
    Page<LeadActivity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Get activity stats for lead.
     */
    @Query("SELECT a.activityType, COUNT(a) FROM LeadActivity a WHERE a.leadId = :leadId GROUP BY a.activityType")
    List<Object[]> getActivityStatsByLead(@Param("leadId") UUID leadId);
}
