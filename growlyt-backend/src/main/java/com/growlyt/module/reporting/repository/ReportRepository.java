package com.growlyt.module.reporting.repository;

import com.growlyt.module.reporting.entity.Report;
import com.growlyt.module.reporting.entity.ReportType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReportRepository extends JpaRepository<Report, UUID> {

    Page<Report> findByOrganizationId(UUID organizationId, Pageable pageable);

    Page<Report> findByOrganizationIdAndReportType(UUID organizationId, ReportType reportType, Pageable pageable);

    @Query("SELECT r FROM Report r WHERE r.isTemplate = true ORDER BY r.name ASC")
    List<Report> findAllTemplates();

    @Query("SELECT r FROM Report r WHERE r.organizationId = :orgId AND r.isTemplate = false ORDER BY r.updatedAt DESC")
    List<Report> findNonTemplatesByOrganization(@Param("orgId") UUID organizationId);

    @Query("SELECT r FROM Report r WHERE r.templateId = :templateId")
    List<Report> findByTemplateId(@Param("templateId") String templateId);

    long countByOrganizationId(UUID organizationId);
}
