package com.growlyt.module.enterprise.service;

import com.growlyt.common.dto.PagedResponse;
import com.growlyt.common.exception.*;
import com.growlyt.module.enterprise.dto.*;
import com.growlyt.module.enterprise.entity.ActivityComment;
import com.growlyt.module.enterprise.entity.TaskAssignment;
import com.growlyt.module.enterprise.repository.ActivityCommentRepository;
import com.growlyt.module.enterprise.repository.TaskAssignmentRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for team collaboration features.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CollaborationService {

    private final ActivityCommentRepository commentRepository;
    private final TaskAssignmentRepository taskRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final EnterpriseAuditService auditService;

    // ==================== Comments ====================

    /**
     * Get comments for a resource.
     */
    @Transactional(readOnly = true)
    public List<CommentResponse> getComments(UUID organizationId, String resourceType,
                                              UUID resourceId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, null);

        List<ActivityComment> comments = commentRepository
                .findByResourceTypeAndResourceIdAndParentIsNullOrderByCreatedAtAsc(resourceType, resourceId);

        return comments.stream()
                .map(c -> mapToCommentResponse(c, true))
                .collect(Collectors.toList());
    }

    /**
     * Create a comment.
     */
    @Transactional
    public CommentResponse createComment(UUID organizationId, CommentRequest request, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, null);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        ActivityComment parent = null;
        if (request.getParentId() != null) {
            parent = commentRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", request.getParentId()));
        }

        ActivityComment comment = ActivityComment.builder()
                .organization(org)
                .resourceType(request.getResourceType())
                .resourceId(request.getResourceId())
                .user(user)
                .content(request.getContent())
                .parent(parent)
                .mentionedUsers(request.getMentionedUsers() != null ? request.getMentionedUsers() : List.of())
                .isResolved(false)
                .build();

        comment = commentRepository.save(comment);

        log.info("Comment created by {} on {} {}", userId, request.getResourceType(), request.getResourceId());

        return mapToCommentResponse(comment, false);
    }

    /**
     * Update a comment.
     */
    @Transactional
    public CommentResponse updateComment(UUID organizationId, UUID commentId, String content, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, null);

        ActivityComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));

        // Only author can edit
        if (!comment.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only edit your own comments");
        }

        comment.setContent(content);
        comment = commentRepository.save(comment);

        return mapToCommentResponse(comment, false);
    }

    /**
     * Delete a comment.
     */
    @Transactional
    public void deleteComment(UUID organizationId, UUID commentId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, null);

        ActivityComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));

        // Only author or admin can delete
        OrganizationMember member = memberRepository.findByOrganization_IdAndUser_Id(organizationId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this organization"));

        if (!comment.getUser().getId().equals(userId) && !member.isAdmin()) {
            throw new ForbiddenException("You do not have permission to delete this comment");
        }

        commentRepository.delete(comment);
        log.info("Comment {} deleted by {}", commentId, userId);
    }

    /**
     * Resolve a comment.
     */
    @Transactional
    public CommentResponse resolveComment(UUID organizationId, UUID commentId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, null);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        ActivityComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));

        comment.resolve(user);
        comment = commentRepository.save(comment);

        return mapToCommentResponse(comment, false);
    }

    // ==================== Tasks ====================

    /**
     * Get tasks for user.
     */
    @Transactional(readOnly = true)
    public PagedResponse<TaskResponse> getUserTasks(UUID organizationId, UUID targetUserId,
                                                     UUID actorId, Pageable pageable) {
        getOrganizationWithPermission(organizationId, actorId, null);

        Page<TaskAssignment> tasks = taskRepository.findByAssignedTo_IdOrderByCreatedAtDesc(targetUserId, pageable);

        return PagedResponse.from(tasks.map(this::mapToTaskResponse));
    }

    /**
     * Get tasks for a resource.
     */
    @Transactional(readOnly = true)
    public List<TaskResponse> getResourceTasks(UUID organizationId, String resourceType,
                                                UUID resourceId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, null);

        List<TaskAssignment> tasks = taskRepository.findByResourceTypeAndResourceId(resourceType, resourceId);

        return tasks.stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }

    /**
     * Create a task.
     */
    @Transactional
    public TaskResponse createTask(UUID organizationId, TaskRequest request, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, null);
        User assignedBy = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        User assignedTo = userRepository.findById(request.getAssignedTo())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getAssignedTo()));

        // Verify assignee is in organization
        if (!memberRepository.existsByOrganization_IdAndUser_Id(organizationId, request.getAssignedTo())) {
            throw new ValidationException("User is not a member of this organization")
                    .addFieldError("assignedTo", "User is not a member of this organization", request.getAssignedTo());
        }

        TaskAssignment task = TaskAssignment.builder()
                .organization(org)
                .title(request.getTitle())
                .description(request.getDescription())
                .resourceType(request.getResourceType())
                .resourceId(request.getResourceId())
                .assignedTo(assignedTo)
                .assignedBy(assignedBy)
                .dueDate(request.getDueDate())
                .priority(request.getPriority())
                .status("pending")
                .build();

        task = taskRepository.save(task);

        auditService.logAction(org, assignedBy, "task.create", "Task", task.getId(),
                task.getTitle(), null);

        log.info("Task {} created by {} assigned to {}", task.getId(), userId, request.getAssignedTo());

        return mapToTaskResponse(task);
    }

    /**
     * Update a task.
     */
    @Transactional
    public TaskResponse updateTask(UUID organizationId, UUID taskId, TaskUpdateRequest request, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, null);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        TaskAssignment task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        if (!task.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Task does not belong to this organization");
        }

        // Update fields
        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getAssignedTo() != null) {
            User newAssignee = userRepository.findById(request.getAssignedTo())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getAssignedTo()));
            if (!memberRepository.existsByOrganization_IdAndUser_Id(organizationId, request.getAssignedTo())) {
                throw new ValidationException("User is not a member of this organization")
                        .addFieldError("assignedTo", "User is not a member of this organization", request.getAssignedTo());
            }
            task.setAssignedTo(newAssignee);
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        if (request.getStatus() != null) {
            switch (request.getStatus().toLowerCase()) {
                case "pending" -> task.setStatus("pending");
                case "in_progress" -> task.startProgress();
                case "completed" -> task.complete();
                case "cancelled" -> task.cancel();
                default -> throw new ValidationException("Invalid status")
                        .addFieldError("status", "Invalid status value", request.getStatus());
            }
        }

        task = taskRepository.save(task);

        auditService.logAction(org, user, "task.update", "Task", task.getId(),
                task.getTitle(), null);

        return mapToTaskResponse(task);
    }

    // Helper methods

    private Organization getOrganizationWithPermission(UUID organizationId, UUID userId, String permission) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        OrganizationMember member = memberRepository.findByOrganization_IdAndUser_Id(organizationId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this organization"));

        if (permission != null && !member.hasPermission(permission) && !member.hasPermission("*")) {
            throw new ForbiddenException("You do not have permission to perform this action");
        }

        return org;
    }

    private CommentResponse mapToCommentResponse(ActivityComment comment, boolean includeReplies) {
        User author = comment.getUser();

        List<CommentResponse> replies = null;
        if (includeReplies) {
            List<ActivityComment> replyList = commentRepository.findByParent_IdOrderByCreatedAtAsc(comment.getId());
            replies = replyList.stream()
                    .map(r -> mapToCommentResponse(r, false))
                    .collect(Collectors.toList());
        }

        return CommentResponse.builder()
                .id(comment.getId())
                .resourceType(comment.getResourceType())
                .resourceId(comment.getResourceId())
                .author(CommentResponse.AuthorInfo.builder()
                        .id(author.getId())
                        .name(author.getFullName())
                        .email(author.getEmail())
                        .avatarUrl(author.getAvatarUrl())
                        .build())
                .content(comment.getContent())
                .parentId(comment.getParent() != null ? comment.getParent().getId() : null)
                .mentionedUsers(comment.getMentionedUsers())
                .isResolved(comment.getIsResolved())
                .resolvedBy(comment.getResolvedBy() != null ?
                        CommentResponse.ResolverInfo.builder()
                                .id(comment.getResolvedBy().getId())
                                .name(comment.getResolvedBy().getFullName())
                                .build() : null)
                .resolvedAt(comment.getResolvedAt())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .replies(replies)
                .replyCount(replies != null ? replies.size() : 0)
                .build();
    }

    private TaskResponse mapToTaskResponse(TaskAssignment task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .resourceType(task.getResourceType())
                .resourceId(task.getResourceId())
                .assignedTo(TaskResponse.UserInfo.builder()
                        .id(task.getAssignedTo().getId())
                        .name(task.getAssignedTo().getFullName())
                        .email(task.getAssignedTo().getEmail())
                        .avatarUrl(task.getAssignedTo().getAvatarUrl())
                        .build())
                .assignedBy(TaskResponse.UserInfo.builder()
                        .id(task.getAssignedBy().getId())
                        .name(task.getAssignedBy().getFullName())
                        .email(task.getAssignedBy().getEmail())
                        .avatarUrl(task.getAssignedBy().getAvatarUrl())
                        .build())
                .dueDate(task.getDueDate())
                .priority(task.getPriority())
                .status(task.getStatus())
                .completedAt(task.getCompletedAt())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .isOverdue(task.isOverdue())
                .build();
    }
}
