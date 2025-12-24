package com.growlyt.module.organization.service;

import com.growlyt.common.exception.*;
import com.growlyt.common.util.SlugUtil;
import com.growlyt.module.auth.security.TokenHashingService;
import com.growlyt.module.auth.service.EmailService;
import com.growlyt.module.organization.dto.*;
import com.growlyt.module.organization.entity.*;
import com.growlyt.module.organization.repository.*;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for organization management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final OrganizationInvitationRepository invitationRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final TokenHashingService tokenHashingService;
    private final EmailService emailService;
    private final AuditService auditService;

    /**
     * Get organizations for a user.
     */
    @Transactional(readOnly = true)
    public List<OrganizationResponse> getUserOrganizations(UUID userId) {
        List<Organization> organizations = organizationRepository.findByUserId(userId);
        return organizations.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get organization by ID (with permission check).
     */
    @Transactional(readOnly = true)
    public OrganizationResponse getOrganization(UUID organizationId, UUID userId) {
        Organization organization = getOrganizationWithPermission(organizationId, userId, "org:read");
        return mapToResponse(organization);
    }

    /**
     * Create a new organization.
     */
    @Transactional
    public OrganizationResponse createOrganization(CreateOrganizationRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Generate unique slug
        String slug = generateUniqueSlug(request.getName());

        // Create organization
        Organization organization = Organization.builder()
                .name(request.getName().trim())
                .slug(slug)
                .websiteUrl(request.getWebsiteUrl())
                .industry(request.getIndustry())
                .companySize(request.getCompanySize())
                .timezone(request.getTimezone() != null ? request.getTimezone() : "UTC")
                .subscriptionStatus(SubscriptionStatus.TRIALING)
                .trialEndsAt(Instant.now().plus(14, ChronoUnit.DAYS))
                .build();
        organization = organizationRepository.save(organization);

        // Get OWNER role
        Role ownerRole = roleRepository.findOwnerRole()
                .orElseThrow(() -> new ServiceUnavailableException("System roles not configured"));

        // Create membership
        OrganizationMember membership = OrganizationMember.builder()
                .organization(organization)
                .user(user)
                .role(ownerRole)
                .isPrimary(false) // User already has a primary org
                .acceptedAt(Instant.now())
                .build();
        organizationMemberRepository.save(membership);

        // Audit log
        auditService.logAsync("Organization", organization.getId(), "CREATE", null,
                Map.of("name", organization.getName()));

        log.info("Organization created: {} by user: {}", organization.getId(), userId);

        return mapToResponse(organization);
    }

    /**
     * Update organization.
     */
    @Transactional
    public OrganizationResponse updateOrganization(UUID organizationId, UpdateOrganizationRequest request, UUID userId) {
        Organization organization = getOrganizationWithPermission(organizationId, userId, "org:update");

        // Update fields if provided
        if (request.getName() != null) {
            organization.setName(request.getName().trim());
        }
        if (request.getWebsiteUrl() != null) {
            organization.setWebsiteUrl(request.getWebsiteUrl());
        }
        if (request.getIndustry() != null) {
            organization.setIndustry(request.getIndustry());
        }
        if (request.getCompanySize() != null) {
            organization.setCompanySize(request.getCompanySize());
        }
        if (request.getTimezone() != null) {
            organization.setTimezone(request.getTimezone());
        }
        if (request.getSettings() != null) {
            Map<String, Object> settings = organization.getSettings();
            settings.putAll(request.getSettings());
            organization.setSettings(settings);
        }

        organization = organizationRepository.save(organization);

        // Audit log
        auditService.logAsync("Organization", organizationId, "UPDATE", null,
                Map.of("fields", "settings"));

        return mapToResponse(organization);
    }

    /**
     * Delete organization.
     */
    @Transactional
    public void deleteOrganization(UUID organizationId, UUID userId) {
        Organization organization = getOrganizationWithPermission(organizationId, userId, "*");

        // Only OWNER can delete
        OrganizationMember member = organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this organization"));

        if (!member.isOwner()) {
            throw new ForbiddenException("Only the owner can delete the organization");
        }

        // Check if this is the user's last organization
        List<OrganizationMember> userMemberships = organizationMemberRepository.findByUser_Id(userId);
        if (userMemberships.size() <= 1) {
            throw new BusinessException("CANNOT_DELETE", "Cannot delete your only organization");
        }

        // Delete organization (cascades to members and invitations)
        organizationRepository.delete(organization);

        // Audit log
        auditService.logAsync("Organization", organizationId, "DELETE", null,
                Map.of("name", organization.getName()));

        log.info("Organization deleted: {} by user: {}", organizationId, userId);
    }

    /**
     * Switch user's active organization.
     */
    @Transactional
    public Map<String, Object> switchOrganization(UUID organizationId, UUID userId) {
        // Verify user is member of target organization
        OrganizationMember targetMembership = organizationMemberRepository
                .findByOrganization_IdAndUser_Id(organizationId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this organization"));

        // Clear primary flag from all user's memberships
        organizationMemberRepository.clearPrimaryForUser(userId);

        // Set new primary
        targetMembership.setIsPrimary(true);
        organizationMemberRepository.save(targetMembership);

        Organization organization = targetMembership.getOrganization();
        Role role = targetMembership.getRole();

        return Map.of(
                "message", "Switched to organization: " + organization.getName(),
                "organization", Map.of(
                        "id", organization.getId(),
                        "name", organization.getName(),
                        "slug", organization.getSlug()
                ),
                "role", role.getName(),
                "permissions", role.getPermissions()
        );
    }

    /**
     * Get organization members.
     */
    @Transactional(readOnly = true)
    public Page<OrganizationMemberResponse> getMembers(UUID organizationId, UUID userId, Pageable pageable) {
        getOrganizationWithPermission(organizationId, userId, "users:read");

        Page<OrganizationMember> members = organizationMemberRepository.findByOrganization_Id(organizationId, pageable);
        return members.map(this::mapToMemberResponse);
    }

    /**
     * Invite a member to organization.
     */
    @Transactional
    public InvitationResponse inviteMember(UUID organizationId, InviteMemberRequest request, UUID inviterId) {
        Organization organization = getOrganizationWithPermission(organizationId, inviterId, "users:create");

        User inviter = userRepository.findById(inviterId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", inviterId));

        // Check member limit
        long currentMembers = organizationMemberRepository.countByOrganization_Id(organizationId);
        if (currentMembers >= organization.getMemberLimit()) {
            throw new BusinessException("MEMBER_LIMIT_REACHED",
                    "Organization has reached its member limit. Please upgrade your plan.");
        }

        // Check if user already exists in organization
        String email = request.getEmail().toLowerCase().trim();
        if (organizationMemberRepository.existsByOrganization_IdAndUser_Id(organizationId,
                userRepository.findByEmailIgnoreCase(email).map(User::getId).orElse(null))) {
            throw new ConflictException("User is already a member of this organization");
        }

        // Check if invitation already exists
        if (invitationRepository.existsByOrganizationIdAndEmail(organizationId, email)) {
            // Delete existing invitation
            invitationRepository.deleteByOrganizationIdAndEmail(organizationId, email);
        }

        // Get role
        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", request.getRoleId()));

        // Cannot invite as owner
        if ("OWNER".equals(role.getName())) {
            throw new BusinessException("INVALID_ROLE", "Cannot invite someone as Owner");
        }

        // Generate invitation token
        String token = tokenHashingService.generateShortToken();
        OrganizationInvitation invitation = OrganizationInvitation.builder()
                .organization(organization)
                .email(email)
                .role(role)
                .tokenHash(tokenHashingService.hashToken(token))
                .invitedBy(inviter)
                .expiresAt(Instant.now().plus(7, ChronoUnit.DAYS))
                .build();
        invitation = invitationRepository.save(invitation);

        // Send invitation email
        emailService.sendInvitationEmail(
                email,
                inviter.getFullName(),
                organization.getName(),
                role.getName(),
                token
        );

        // Audit log
        auditService.logAsync("OrganizationInvitation", invitation.getId(), "CREATE", null,
                Map.of("email", email, "role", role.getName()));

        log.info("Invitation sent to {} for organization {}", email, organizationId);

        return InvitationResponse.builder()
                .id(invitation.getId())
                .email(email)
                .roleName(role.getName())
                .invitedByName(inviter.getFullName())
                .expiresAt(invitation.getExpiresAt())
                .createdAt(invitation.getCreatedAt())
                .build();
    }

    /**
     * Accept invitation.
     */
    @Transactional
    public Map<String, Object> acceptInvitation(String token, UUID userId) {
        String tokenHash = tokenHashingService.hashToken(token);
        OrganizationInvitation invitation = invitationRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BusinessException("INVALID_TOKEN", "Invalid or expired invitation"));

        if (!invitation.isValid()) {
            throw new BusinessException("INVALID_TOKEN", "Invitation has expired");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Verify email matches
        if (!invitation.getEmail().equalsIgnoreCase(user.getEmail())) {
            throw new ForbiddenException("This invitation was sent to a different email address");
        }

        // Mark invitation as accepted
        invitation.markAccepted();
        invitationRepository.save(invitation);

        // Create membership
        OrganizationMember membership = OrganizationMember.builder()
                .organization(invitation.getOrganization())
                .user(user)
                .role(invitation.getRole())
                .invitedBy(invitation.getInvitedBy())
                .acceptedAt(Instant.now())
                .isPrimary(false)
                .build();
        organizationMemberRepository.save(membership);

        Organization org = invitation.getOrganization();

        // Audit log
        auditService.logAsync("OrganizationMember", membership.getId(), "CREATE", null,
                Map.of("userId", userId.toString(), "organizationId", org.getId().toString()));

        return Map.of(
                "message", "Successfully joined " + org.getName(),
                "organization", Map.of(
                        "id", org.getId(),
                        "name", org.getName(),
                        "slug", org.getSlug()
                )
        );
    }

    /**
     * Update member role.
     */
    @Transactional
    public OrganizationMemberResponse updateMemberRole(UUID organizationId, UUID memberId,
                                                       UpdateMemberRoleRequest request, UUID actorId) {
        getOrganizationWithPermission(organizationId, actorId, "users:update");

        OrganizationMember member = organizationMemberRepository
                .findByOrganization_IdAndUser_Id(organizationId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member", "userId", memberId));

        // Cannot change owner's role
        if (member.isOwner()) {
            throw new BusinessException("CANNOT_CHANGE_OWNER", "Cannot change owner's role");
        }

        // Cannot change to owner
        Role newRole = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", request.getRoleId()));

        if ("OWNER".equals(newRole.getName())) {
            throw new BusinessException("INVALID_ROLE", "Cannot change role to Owner");
        }

        member.setRole(newRole);
        member = organizationMemberRepository.save(member);

        // Audit log
        auditService.logAsync("OrganizationMember", member.getId(), "UPDATE", null,
                Map.of("newRole", newRole.getName()));

        return mapToMemberResponse(member);
    }

    /**
     * Remove member from organization.
     */
    @Transactional
    public void removeMember(UUID organizationId, UUID memberId, UUID actorId) {
        getOrganizationWithPermission(organizationId, actorId, "users:delete");

        OrganizationMember member = organizationMemberRepository
                .findByOrganization_IdAndUser_Id(organizationId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member", "userId", memberId));

        // Cannot remove owner
        if (member.isOwner()) {
            throw new BusinessException("CANNOT_REMOVE_OWNER", "Cannot remove the organization owner");
        }

        // Cannot remove self if admin (need explicit leave)
        if (memberId.equals(actorId)) {
            throw new BusinessException("USE_LEAVE", "Use leave organization instead of removing yourself");
        }

        organizationMemberRepository.delete(member);

        // Audit log
        auditService.logAsync("OrganizationMember", member.getId(), "DELETE", null,
                Map.of("userId", memberId.toString()));

        log.info("Member {} removed from organization {} by {}", memberId, organizationId, actorId);
    }

    /**
     * Get available roles.
     */
    @Transactional(readOnly = true)
    public List<RoleResponse> getRoles(UUID organizationId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, "org:read");

        List<Role> roles = roleRepository.findAllForOrganization(organizationId);
        return roles.stream()
                .map(r -> RoleResponse.builder()
                        .id(r.getId())
                        .name(r.getName())
                        .description(r.getDescription())
                        .permissions(r.getPermissions())
                        .isSystem(r.getIsSystem())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Get pending invitations.
     */
    @Transactional(readOnly = true)
    public List<InvitationResponse> getPendingInvitations(UUID organizationId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, "users:read");

        List<OrganizationInvitation> invitations = invitationRepository
                .findPendingByOrganizationId(organizationId, Instant.now());

        return invitations.stream()
                .map(inv -> InvitationResponse.builder()
                        .id(inv.getId())
                        .email(inv.getEmail())
                        .roleName(inv.getRole().getName())
                        .invitedByName(inv.getInvitedBy().getFullName())
                        .expiresAt(inv.getExpiresAt())
                        .createdAt(inv.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Cancel invitation.
     */
    @Transactional
    public void cancelInvitation(UUID organizationId, UUID invitationId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, "users:delete");

        OrganizationInvitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation", "id", invitationId));

        if (!invitation.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Invitation does not belong to this organization");
        }

        invitationRepository.delete(invitation);

        log.info("Invitation {} canceled for organization {}", invitationId, organizationId);
    }

    // Helper methods

    private Organization getOrganizationWithPermission(UUID organizationId, UUID userId, String permission) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        OrganizationMember member = organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this organization"));

        if (!member.hasPermission(permission) && !member.hasPermission("*")) {
            throw new ForbiddenException("You do not have permission to perform this action");
        }

        return organization;
    }

    private String generateUniqueSlug(String name) {
        String baseSlug = SlugUtil.slugify(name);
        String slug = baseSlug;
        int counter = 1;

        while (organizationRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + counter++;
        }

        return slug;
    }

    private OrganizationResponse mapToResponse(Organization organization) {
        long memberCount = organizationMemberRepository.countByOrganization_Id(organization.getId());

        return OrganizationResponse.builder()
                .id(organization.getId())
                .name(organization.getName())
                .slug(organization.getSlug())
                .logoUrl(organization.getLogoUrl())
                .websiteUrl(organization.getWebsiteUrl())
                .industry(organization.getIndustry())
                .companySize(organization.getCompanySize())
                .timezone(organization.getTimezone())
                .settings(organization.getSettings())
                .subscriptionTier(organization.getSubscriptionTier().name())
                .subscriptionStatus(organization.getSubscriptionStatus().name())
                .trialEndsAt(organization.getTrialEndsAt())
                .memberCount((int) memberCount)
                .memberLimit(organization.getMemberLimit())
                .createdAt(organization.getCreatedAt())
                .updatedAt(organization.getUpdatedAt())
                .build();
    }

    private OrganizationMemberResponse mapToMemberResponse(OrganizationMember member) {
        User user = member.getUser();
        Role role = member.getRole();

        return OrganizationMemberResponse.builder()
                .id(member.getId())
                .user(OrganizationMemberResponse.UserInfo.builder()
                        .id(user.getId())
                        .email(user.getEmail())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .avatarUrl(user.getAvatarUrl())
                        .status(user.getStatus().name())
                        .build())
                .role(OrganizationMemberResponse.RoleInfo.builder()
                        .id(role.getId())
                        .name(role.getName())
                        .description(role.getDescription())
                        .permissions(role.getPermissions())
                        .build())
                .invitedAt(member.getInvitedAt())
                .acceptedAt(member.getAcceptedAt())
                .isPrimary(member.getIsPrimary())
                .build();
    }
}
