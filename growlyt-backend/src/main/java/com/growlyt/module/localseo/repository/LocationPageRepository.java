package com.growlyt.module.localseo.repository;

import com.growlyt.module.localseo.entity.LocationPage;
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
 * Repository for Location Page operations.
 */
@Repository
public interface LocationPageRepository extends JpaRepository<LocationPage, UUID> {

    Page<LocationPage> findByOrganizationIdOrderByLocationNameAsc(UUID organizationId, Pageable pageable);

    Optional<LocationPage> findByOrganizationIdAndId(UUID organizationId, UUID id);

    Optional<LocationPage> findByWebsiteIdAndSlug(UUID websiteId, String slug);

    List<LocationPage> findByOrganizationIdAndStatusOrderByLocationNameAsc(UUID organizationId, String status);

    List<LocationPage> findByOrganizationIdAndPageTypeOrderByLocationNameAsc(UUID organizationId, String pageType);

    @Query("SELECT l FROM LocationPage l WHERE l.organizationId = :orgId AND l.status = 'published' ORDER BY l.trafficLast30Days DESC")
    List<LocationPage> findTopPerformingPages(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(l) FROM LocationPage l WHERE l.organizationId = :orgId")
    long countByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(l) FROM LocationPage l WHERE l.organizationId = :orgId AND l.status = 'published'")
    long countPublishedPages(@Param("orgId") UUID organizationId);

    @Query("SELECT SUM(l.trafficLast30Days) FROM LocationPage l WHERE l.organizationId = :orgId AND l.status = 'published'")
    Long getTotalTraffic(@Param("orgId") UUID organizationId);

    @Query("SELECT l.pageType, COUNT(l) FROM LocationPage l WHERE l.organizationId = :orgId GROUP BY l.pageType")
    List<Object[]> countByPageType(@Param("orgId") UUID organizationId);

    boolean existsByWebsiteIdAndSlug(UUID websiteId, String slug);
}
