package com.growlyt.module.enterprise.repository;

import com.growlyt.module.enterprise.entity.ActivityComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ActivityCommentRepository extends JpaRepository<ActivityComment, UUID> {

    List<ActivityComment> findByResourceTypeAndResourceIdAndParentIsNullOrderByCreatedAtAsc(String resourceType, UUID resourceId);

    Page<ActivityComment> findByResourceTypeAndResourceIdOrderByCreatedAtDesc(String resourceType, UUID resourceId, Pageable pageable);

    List<ActivityComment> findByParent_IdOrderByCreatedAtAsc(UUID parentId);

    List<ActivityComment> findByResourceTypeAndResourceIdAndIsResolvedFalse(String resourceType, UUID resourceId);

    long countByResourceTypeAndResourceIdAndIsResolvedFalse(String resourceType, UUID resourceId);

    @Query("SELECT ac FROM ActivityComment ac WHERE :userId MEMBER OF ac.mentionedUsers ORDER BY ac.createdAt DESC")
    Page<ActivityComment> findMentioningUser(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT ac FROM ActivityComment ac WHERE ac.organization.id = :orgId AND :userId MEMBER OF ac.mentionedUsers AND ac.isResolved = false ORDER BY ac.createdAt DESC")
    List<ActivityComment> findUnresolvedMentionsForUser(@Param("orgId") UUID organizationId, @Param("userId") UUID userId);

    long countByOrganization_Id(UUID organizationId);

    Page<ActivityComment> findByUser_IdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}
