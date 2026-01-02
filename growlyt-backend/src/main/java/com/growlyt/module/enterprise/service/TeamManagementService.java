package com.growlyt.module.enterprise.service;

import com.growlyt.common.exception.*;
import com.growlyt.module.auth.security.TokenHashingService;
import com.growlyt.module.auth.service.EmailService;
import com.growlyt.module.enterprise.dto.*;
import com.growlyt.module.enterprise.entity.*;
import com.growlyt.module.enterprise.repository.*;
import com.growlyt.module.organization.entity.*;
import com.growlyt.module.organization.repository.*;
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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for enterprise team management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeamManagementService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final TeamInvitationRepository invitationRepository;
    private final RoleRepository roleRepository;
    private final CustomRoleRepository customRoleRepository;
    private final UserRepository userRepository;
    private final UserMfaSettingsRepository mfaSettingsRepository;
    private final SsoConfigurationRepository ssoConfigRepository;
    private final TokenHashingService tokenHashingService;
    private final EmailService emailService;
    private final EnterpriseAuditService auditService;

    /**
     * Get team members with pending invitations.
     */
    @Transactional(readOnly = true)
    public TeamMembersListResponse getTeamMembers(UUID organizationId, UUID userId, Pageable pageable) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "team.view");

        Page<OrganizationMember> membersPage = memberRepository.findByOrganization_Id(organizationId, pageable);
        List<TeamInvitation> pendingInvitations = invitationRepository.findPendingByOrganizationId(
                organizationId, Instant.now());

        List<TeamMemberResponse> members = membersPage.getContent().stream()
                .map(this::mapToTeamMemberResponse)
                .collect(Collectors.toList());

        List<InvitationResponse> invitations = pendingInvitations.stream()
                .map(this::mapToInvitationResponse)
                .collect(Collectors.toList());

        long totalMembers = memberRepository.countByOrganization_Id(organizationId);
        long activeMembers = members.stream().filter(m -> "ACTIVE".equals(m.getStatus())).count();

        return TeamMembersListResponse.builder()
                .items(members)
                .pendingInvitations(invitations)
                .summary(TeamMembersListResponse.Summary.builder()
                        .totalMembers((int) totalMembers)
                        .activeMembers((int) activeMembers)
                        .pendingInvitations(pendingInvitations.size())
                        .seatLimit(org.getMemberLimit())
                        .seatsUsed((int) totalMembers + pendingInvitations.size())
                        .build())
                .build();
    }

    /**
     * Get single team member.
     */
    @Transactional(readOnly = true)
    public TeamMemberResponse getTeamMember(UUID organizationId, UUID memberId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, "team.view");

        OrganizationMember member = memberRepository.findByOrganization_IdAndUser_Id(organizationId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("TeamMember", "userId", memberId));

        return mapToTeamMemberResponse(member);
    }

    /**
     * Invite a new team member.
     */
    @Transactional
    public InvitationResponse inviteMember(UUID organizationId, InviteMemberRequest request, UUID inviterId) {
        Organization org = getOrganizationWithPermission(organizationId, inviterId, "team.invite");
        User inviter = userRepository.findById(inviterId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", inviterId));

        String email = request.getEmail().toLowerCase().trim();

        // Check seat limit
        long currentMembers = memberRepository.countByOrganization_Id(organizationId);
        long pendingInvitations = invitationRepository.countPendingByOrganizationId(organizationId, Instant.now());
        if (currentMembers + pendingInvitations >= org.getMemberLimit()) {
            throw new BusinessException("SEAT_LIMIT_REACHED",
                    "Organization has reached its seat limit. Please upgrade your plan.");
        }

        // Check if already a member
        User existingUser = userRepository.findByEmailIgnoreCase(email).orElse(null);
        if (existingUser != null && memberRepository.existsByOrganization_IdAndUser_Id(organizationId, existingUser.getId())) {
            throw new ConflictException("User is already a member of this organization");
        }

        // Check existing pending invitation
        if (invitationRepository.existsByOrganization_IdAndEmailAndStatus(organizationId, email, "pending")) {
            throw new ConflictException("An invitation is already pending for this email address");
        }

        // Get role
        Role role = null;
        CustomRole customRole = null;
        String roleName;

        if (request.getCustomRoleId() != null) {
            customRole = customRoleRepository.findById(request.getCustomRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("CustomRole", "id", request.getCustomRoleId()));
            roleName = customRole.getName();
        } else if (request.getRoleId() != null) {
            role = roleRepository.findById(request.getRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "id", request.getRoleId()));
            if ("OWNER".equals(role.getName())) {
                throw new BusinessException("INVALID_ROLE", "Cannot invite someone as Owner");
            }
            roleName = role.getName();
        } else {
            role = roleRepository.findViewerRole()
                    .orElseThrow(() -> new ServiceUnavailableException("Default role not configured"));
            roleName = role.getName();
        }

        // Generate token
        String token = UUID.randomUUID().toString();

        TeamInvitation invitation = TeamInvitation.builder()
                .organization(org)
                .email(email)
                .role(role)
                .customRole(customRole)
                .invitedBy(inviter)
                .token(token)
                .expiresAt(Instant.now().plus(7, ChronoUnit.DAYS))
                .status("pending")
                .message(request.getMessage())
                .build();

        invitation = invitationRepository.save(invitation);

        // Send invitation email
        if (request.isSendInvitationEmail()) {
            emailService.sendInvitationEmail(
                    email,
                    inviter.getFullName(),
                    org.getName(),
                    roleName,
                    token
            );
        }

        auditService.logTeamAction(org, inviter, "team.invite", email,
                "Invited user with role: " + roleName);

        log.info("Team invitation sent to {} for organization {} by {}", email, organizationId, inviterId);

        return mapToInvitationResponse(invitation);
    }

    /**
     * Resend invitation email.
     */
    @Transactional
    public InvitationResponse resendInvitation(UUID organizationId, UUID invitationId, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "team.invite");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        TeamInvitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation", "id", invitationId));

        if (!invitation.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Invitation does not belong to this organization");
        }

        if (!"pending".equals(invitation.getStatus())) {
            throw new BusinessException("INVALID_STATUS", "Can only resend pending invitations");
        }

        // Generate new token and extend expiry
        String newToken = UUID.randomUUID().toString();
        invitation.setToken(newToken);
        invitation.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        invitation = invitationRepository.save(invitation);

        // Send email
        emailService.sendInvitationEmail(
                invitation.getEmail(),
                user.getFullName(),
                org.getName(),
                invitation.getEffectiveRoleName(),
                newToken
        );

        auditService.logTeamAction(org, user, "team.resend_invitation", invitation.getEmail(),
                "Resent invitation");

        return mapToInvitationResponse(invitation);
    }

    /**
     * Revoke an invitation.
     */
    @Transactional
    public void revokeInvitation(UUID organizationId, UUID invitationId, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "team.invite");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        TeamInvitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation", "id", invitationId));

        if (!invitation.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Invitation does not belong to this organization");
        }

        invitation.revoke();
        invitationRepository.save(invitation);

        auditService.logTeamAction(org, user, "team.revoke_invitation", invitation.getEmail(),
                "Revoked invitation");

        log.info("Invitation {} revoked for organization {}", invitationId, organizationId);
    }

    /**
     * Update team member role.
     */
    @Transactional
    public TeamMemberResponse updateMember(UUID organizationId, UUID memberId, UpdateMemberRequest request, UUID actorId) {
        Organization org = getOrganizationWithPermission(organizationId, actorId, "team.manage");
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", actorId));

        OrganizationMember member = memberRepository.findByOrganization_IdAndUser_Id(organizationId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("TeamMember", "userId", memberId));

        // Cannot change owner's role
        if (member.isOwner()) {
            throw new BusinessException("CANNOT_CHANGE_OWNER", "Cannot change owner's role");
        }

        // Cannot change to owner
        if (request.getRoleId() != null) {
            Role newRole = roleRepository.findById(request.getRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "id", request.getRoleId()));
            if ("OWNER".equals(newRole.getName())) {
                throw new BusinessException("INVALID_ROLE", "Cannot change role to Owner");
            }
            member.setRole(newRole);
        }

        member = memberRepository.save(member);

        auditService.logTeamAction(org, actor, "team.update_role", member.getUser().getEmail(),
                "Updated member role");

        return mapToTeamMemberResponse(member);
    }

    /**
     * Remove team member.
     */
    @Transactional
    public void removeMember(UUID organizationId, UUID memberId, UUID actorId) {
        Organization org = getOrganizationWithPermission(organizationId, actorId, "team.remove");
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", actorId));

        OrganizationMember member = memberRepository.findByOrganization_IdAndUser_Id(organizationId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("TeamMember", "userId", memberId));

        // Cannot remove owner
        if (member.isOwner()) {
            throw new BusinessException("CANNOT_REMOVE_OWNER", "Cannot remove the organization owner");
        }

        // Cannot remove self via this method
        if (memberId.equals(actorId)) {
            throw new BusinessException("USE_LEAVE", "Use leave organization to remove yourself");
        }

        String email = member.getUser().getEmail();
        memberRepository.delete(member);

        auditService.logTeamAction(org, actor, "team.remove", email, "Removed team member");

        log.info("Member {} removed from organization {} by {}", memberId, organizationId, actorId);
    }

    // Helper methods

    private Organization getOrganizationWithPermission(UUID organizationId, UUID userId, String permission) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        OrganizationMember member = memberRepository.findByOrganization_IdAndUser_Id(organizationId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this organization"));

        if (!member.hasPermission(permission) && !member.hasPermission("*")) {
            throw new ForbiddenException("You do not have permission to perform this action");
        }

        return org;
    }

    private TeamMemberResponse mapToTeamMemberResponse(OrganizationMember member) {
        User user = member.getUser();
        Role role = member.getRole();

        boolean mfaEnabled = mfaSettingsRepository.isMfaEnabledForUser(user.getId()).orElse(false);
        boolean ssoConnected = false; // Would check SSO connection status

        List<String> permissions = role.getPermissions();

        return TeamMemberResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getFullName())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .avatarUrl(user.getAvatarUrl())
                .role(role.getName())
                .status(user.getStatus().name())
                .lastActive(user.getLastLoginAt())
                .mfaEnabled(mfaEnabled)
                .ssoConnected(ssoConnected)
                .joinedAt(member.getAcceptedAt())
                .permissions(permissions)
                .build();
    }

    private InvitationResponse mapToInvitationResponse(TeamInvitation invitation) {
        return InvitationResponse.builder()
                .id(invitation.getId())
                .email(invitation.getEmail())
                .role(invitation.getEffectiveRoleName())
                .roleName(invitation.getEffectiveRoleName())
                .invitedBy(invitation.getInvitedBy().getEmail())
                .invitedByName(invitation.getInvitedBy().getFullName())
                .invitedAt(invitation.getCreatedAt())
                .expiresAt(invitation.getExpiresAt())
                .status(invitation.getStatus())
                .message(invitation.getMessage())
                .build();
    }
}
