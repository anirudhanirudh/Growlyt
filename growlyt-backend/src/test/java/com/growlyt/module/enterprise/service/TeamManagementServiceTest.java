package com.growlyt.module.enterprise.service;

import com.growlyt.common.exception.ForbiddenException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.enterprise.dto.TeamMembersListResponse;
import com.growlyt.module.enterprise.repository.CustomRoleRepository;
import com.growlyt.module.enterprise.repository.TeamInvitationRepository;
import com.growlyt.module.enterprise.repository.UserMfaSettingsRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.entity.Role;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.organization.repository.RoleRepository;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TeamManagementService Unit Tests")
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class TeamManagementServiceTest {

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private OrganizationMemberRepository memberRepository;

    @Mock
    private TeamInvitationRepository invitationRepository;

    @Mock
    private CustomRoleRepository customRoleRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EnterpriseAuditService auditService;

    @Mock
    private UserMfaSettingsRepository mfaSettingsRepository;

    @InjectMocks
    private TeamManagementService teamManagementService;

    private Organization testOrganization;
    private User inviterUser;
    private Role ownerRole;
    private OrganizationMember ownerMember;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testOrganization = new Organization();
        testOrganization.setId(UUID.randomUUID());
        testOrganization.setName("Test Organization");
        testOrganization.setSlug("test-org");

        inviterUser = User.builder()
                .id(UUID.randomUUID())
                .email("admin@test.com")
                .firstName("Admin")
                .lastName("User")
                .build();

        ownerRole = Role.builder()
                .id(UUID.randomUUID())
                .name("OWNER")
                .isSystem(true)
                .permissions(List.of("*"))
                .build();

        ownerMember = OrganizationMember.builder()
                .id(UUID.randomUUID())
                .organization(testOrganization)
                .user(inviterUser)
                .role(ownerRole)
                .acceptedAt(Instant.now())
                .build();

        pageable = PageRequest.of(0, 20);
    }

    @Nested
    @DisplayName("Get Team Members Tests")
    class GetTeamMembersTests {

        @Test
        @DisplayName("should return team members list")
        void getTeamMembers_ShouldReturnMembersList() {
            // Given
            when(organizationRepository.findById(testOrganization.getId()))
                    .thenReturn(Optional.of(testOrganization));
            when(memberRepository.findByOrganization_IdAndUser_Id(testOrganization.getId(), inviterUser.getId()))
                    .thenReturn(Optional.of(ownerMember));
            when(memberRepository.findByOrganization_Id(eq(testOrganization.getId()), any(Pageable.class)))
                    .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(ownerMember)));
            when(invitationRepository.findByOrganization_IdAndStatus(testOrganization.getId(), "pending"))
                    .thenReturn(Collections.emptyList());

            // When
            TeamMembersListResponse response = teamManagementService.getTeamMembers(
                    testOrganization.getId(), inviterUser.getId(), pageable);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getItems()).hasSize(1);
        }

        @Test
        @DisplayName("should throw when organization not found")
        void getTeamMembers_ShouldThrowWhenOrgNotFound() {
            // Given
            UUID orgId = UUID.randomUUID();
            when(organizationRepository.findById(orgId))
                    .thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> teamManagementService.getTeamMembers(orgId, inviterUser.getId(), pageable))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("should throw when user is not a member")
        void getTeamMembers_ShouldThrowWhenNotMember() {
            // Given
            when(organizationRepository.findById(testOrganization.getId()))
                    .thenReturn(Optional.of(testOrganization));
            when(memberRepository.findByOrganization_IdAndUser_Id(testOrganization.getId(), inviterUser.getId()))
                    .thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> teamManagementService.getTeamMembers(
                    testOrganization.getId(), inviterUser.getId(), pageable))
                    .isInstanceOf(ForbiddenException.class);
        }
    }
}
