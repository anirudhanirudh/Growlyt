package com.growlyt.module.enterprise.repository;

import com.growlyt.module.enterprise.entity.TaskAssignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface TaskAssignmentRepository extends JpaRepository<TaskAssignment, UUID> {

    Page<TaskAssignment> findByAssignedTo_IdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    List<TaskAssignment> findByAssignedTo_IdAndStatusNot(UUID userId, String status);

    Page<TaskAssignment> findByOrganization_IdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    List<TaskAssignment> findByResourceTypeAndResourceId(String resourceType, UUID resourceId);

    @Query("SELECT ta FROM TaskAssignment ta WHERE ta.assignedTo.id = :userId AND ta.status NOT IN ('completed', 'cancelled') AND ta.dueDate < :now ORDER BY ta.dueDate ASC")
    List<TaskAssignment> findOverdueByUserId(@Param("userId") UUID userId, @Param("now") Instant now);

    @Query("SELECT ta FROM TaskAssignment ta WHERE ta.assignedTo.id = :userId AND ta.status NOT IN ('completed', 'cancelled') ORDER BY ta.dueDate ASC NULLS LAST")
    Page<TaskAssignment> findPendingByUserId(@Param("userId") UUID userId, Pageable pageable);

    long countByAssignedTo_IdAndStatus(UUID userId, String status);

    long countByAssignedTo_IdAndStatusNotIn(UUID userId, List<String> statuses);

    @Query("SELECT ta FROM TaskAssignment ta WHERE ta.organization.id = :orgId AND ta.status = :status ORDER BY ta.createdAt DESC")
    Page<TaskAssignment> findByOrganizationIdAndStatus(@Param("orgId") UUID organizationId, @Param("status") String status, Pageable pageable);

    @Query("SELECT ta.status, COUNT(ta) FROM TaskAssignment ta WHERE ta.organization.id = :orgId GROUP BY ta.status")
    List<Object[]> getStatusCountsByOrganizationId(@Param("orgId") UUID organizationId);
}
