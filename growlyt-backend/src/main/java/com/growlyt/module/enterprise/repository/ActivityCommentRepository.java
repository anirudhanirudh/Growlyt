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

    @Query(value = "SELECT * FROM activity_comments ac WHERE ac.mentioned_users @> :userId::jsonb ORDER BY ac.created_at DESC",
           countQuery = "SELECT COUNT(*) FROM activity_comments ac WHERE ac.mentioned_users @> :userId::jsonb",
           nativeQuery = true)
    Page<ActivityComment> findMentioningUser(@Param("userId") String userId, Pageable pageable);

    @Query(value = "SELECT * FROM activity_comments ac WHERE ac.organization_id = :orgId AND ac.mentioned_users @> :userId::jsonb AND ac.is_resolved = false ORDER BY ac.created_at DESC",
           nativeQuery = true)
    List<ActivityComment> findUnresolvedMentionsForUser(@Param("orgId") UUID organizationId, @Param("userId") String userId);

    long countByOrganization_Id(UUID organizationId);

    Page<ActivityComment> findByUser_IdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}
