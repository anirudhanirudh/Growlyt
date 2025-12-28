package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.FormAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for FormAnalytics entities.
 */
@Repository
public interface FormAnalyticsRepository extends JpaRepository<FormAnalytics, UUID> {

    List<FormAnalytics> findByWebsiteIdOrderByDateBucketDesc(UUID websiteId);

    List<FormAnalytics> findByWebsiteIdAndFormIdOrderByDateBucketDesc(UUID websiteId, String formId);

    @Query("SELECT f FROM FormAnalytics f WHERE f.websiteId = :websiteId " +
           "AND f.dateBucket BETWEEN :startDate AND :endDate ORDER BY f.dateBucket DESC")
    List<FormAnalytics> findByWebsiteAndDateRange(@Param("websiteId") UUID websiteId,
                                                   @Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);

    @Query("SELECT f FROM FormAnalytics f WHERE f.websiteId = :websiteId AND f.formId = :formId " +
           "AND f.dateBucket BETWEEN :startDate AND :endDate ORDER BY f.dateBucket DESC")
    List<FormAnalytics> findByWebsiteAndFormAndDateRange(@Param("websiteId") UUID websiteId,
                                                         @Param("formId") String formId,
                                                         @Param("startDate") LocalDate startDate,
                                                         @Param("endDate") LocalDate endDate);

    Optional<FormAnalytics> findByWebsiteIdAndFormIdAndDateBucket(UUID websiteId, String formId, LocalDate dateBucket);

    @Query("SELECT DISTINCT f.formId FROM FormAnalytics f WHERE f.websiteId = :websiteId ORDER BY f.formId")
    List<String> findDistinctFormIdsByWebsite(@Param("websiteId") UUID websiteId);

    @Query("SELECT SUM(f.totalViews), SUM(f.totalSubmissions) FROM FormAnalytics f " +
           "WHERE f.websiteId = :websiteId AND f.dateBucket BETWEEN :startDate AND :endDate")
    Object[] sumMetricsByWebsiteAndDateRange(@Param("websiteId") UUID websiteId,
                                             @Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);
}
