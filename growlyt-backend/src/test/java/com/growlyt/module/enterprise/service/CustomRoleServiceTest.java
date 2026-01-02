package com.growlyt.module.enterprise.service;

import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ForbiddenException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.enterprise.dto.CustomRoleRequest;
import com.growlyt.module.enterprise.dto.CustomRoleResponse;
import com.growlyt.module.enterprise.entity.CustomRole;
import com.growlyt.module.enterprise.repository.CustomRoleRepository;
import com.growlyt.module.enterprise.repository.PermissionCategoryRepository;
import com.growlyt.module.enterprise.repository.PermissionRepository;
import com.growlyt.module.enterprise.repository.RolePermissionRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.entity.Role;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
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

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomRoleService Unit Tests")
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class CustomRoleServiceTest {

    @Mock
    private CustomRoleRepository customRoleRepository;

    @Mock
    private RolePermissionRepository rolePermissionRepository;

    @Mock
    private PermissionRepository permissionRepository;

    @Mock
    private PermissionCategoryRepository permissionCategoryRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private OrganizationMemberRepository memberRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EnterpriseAuditService auditService;

    @InjectMocks
    private CustomRoleService customRoleService;

    private Organization testOrganization;
    private User testUser;
    private Role ownerRole;
    private OrganizationMember ownerMember;
    private CustomRole existingCustomRole;

    @BeforeEach
    void setUp() {
        testOrganization = new Organization();
        testOrganization.setId(UUID.randomUUID());
        testOrganization.setName("Test Organization");
        testOrganization.setSlug("test-org");

        testUser = User.builder()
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
                .user(testUser)
                .role(ownerRole)
                .acceptedAt(Instant.now())
                .build();

        existingCustomRole = CustomRole.builder()
                .id(UUID.randomUUID())
                .organization(testOrganization)
                .name("Content Manager")
                .description("Can manage content")
                .baseRole("EDITOR")
                .isActive(true)
                .permissions(Collections.emptyList())
                .createdBy(testUser)
                .createdAt(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("Create Custom Role Tests")
    class CreateCustomRoleTests {

        @Test
        @DisplayName("should create custom role with permissions")
        void createRole_ShouldSucceed() {
            // Given
            Map<String, Boolean> permissions = Map.of(
                    "content.create", true,
                    "content.edit", true
            );

            CustomRoleRequest request = CustomRoleRequest.builder()
                    .name("Marketing Editor")
                    .description("Can edit marketing content")
                    .baseRole("EDITOR")
                    .permissions(permissions)
                    .build();

            when(organizationRepository.findById(testOrganization.getId()))
                    .thenReturn(Optional.of(testOrganization));
            when(memberRepository.findByOrganization_IdAndUser_Id(testOrganization.getId(), testUser.getId()))
                    .thenReturn(Optional.of(ownerMember));
            when(userRepository.findById(testUser.getId()))
                    .thenReturn(Optional.of(testUser));
            when(customRoleRepository.existsByOrganization_IdAndName(testOrganization.getId(), "Marketing Editor"))
                    .thenReturn(false);
            when(customRoleRepository.countByOrganization_Id(testOrganization.getId()))
                    .thenReturn(0L);
            when(customRoleRepository.save(any(CustomRole.class)))
                    .thenAnswer(inv -> {
                        CustomRole role = inv.getArgument(0);
                        role.setId(UUID.randomUUID());
                        role.setPermissions(Collections.emptyList());
                        return role;
                    });
            when(customRoleRepository.findByIdWithPermissions(any(UUID.class)))
                    .thenReturn(Optional.of(existingCustomRole));

            // When
            CustomRoleResponse response = customRoleService.createCustomRole(
                    testOrganization.getId(), request, testUser.getId());

            // Then
            assertThat(response).isNotNull();
            verify(customRoleRepository).save(any(CustomRole.class));
        }

        @Test
        @DisplayName("should reject duplicate role name")
        void createRole_ShouldRejectDuplicateName() {
            // Given
            CustomRoleRequest request = CustomRoleRequest.builder()
                    .name("Content Manager")
                    .baseRole("EDITOR")
                    .build();

            when(organizationRepository.findById(testOrganization.getId()))
                    .thenReturn(Optional.of(testOrganization));
            when(memberRepository.findByOrganization_IdAndUser_Id(testOrganization.getId(), testUser.getId()))
                    .thenReturn(Optional.of(ownerMember));
            when(userRepository.findById(testUser.getId()))
                    .thenReturn(Optional.of(testUser));
            when(customRoleRepository.existsByOrganization_IdAndName(testOrganization.getId(), "Content Manager"))
                    .thenReturn(true);

            // When/Then
            assertThatThrownBy(() -> customRoleService.createCustomRole(
                    testOrganization.getId(), request, testUser.getId()))
                    .isInstanceOf(ConflictException.class);
        }
    }

    @Nested
    @DisplayName("Get Roles Tests")
    class GetRolesTests {

        @Test
        @DisplayName("should return custom roles for organization")
        void getRoles_ShouldReturnRolesList() {
            // Given
            when(organizationRepository.findById(testOrganization.getId()))
                    .thenReturn(Optional.of(testOrganization));
            when(memberRepository.findByOrganization_IdAndUser_Id(testOrganization.getId(), testUser.getId()))
                    .thenReturn(Optional.of(ownerMember));
            when(customRoleRepository.findByOrganizationIdWithPermissions(testOrganization.getId()))
                    .thenReturn(List.of(existingCustomRole));

            // When
            List<CustomRoleResponse> roles = customRoleService.getCustomRoles(
                    testOrganization.getId(), testUser.getId());

            // Then
            assertThat(roles).hasSize(1);
            assertThat(roles.get(0).getName()).isEqualTo("Content Manager");
        }

        @Test
        @DisplayName("should throw forbidden when user lacks permission")
        void getRoles_ShouldThrowForbidden() {
            // Given
            Role viewerRole = Role.builder()
                    .id(UUID.randomUUID())
                    .name("VIEWER")
                    .isSystem(true)
                    .build();

            OrganizationMember viewerMember = OrganizationMember.builder()
                    .id(UUID.randomUUID())
                    .organization(testOrganization)
                    .user(testUser)
                    .role(viewerRole)
                    .acceptedAt(Instant.now())
                    .build();

            when(organizationRepository.findById(testOrganization.getId()))
                    .thenReturn(Optional.of(testOrganization));
            when(memberRepository.findByOrganization_IdAndUser_Id(testOrganization.getId(), testUser.getId()))
                    .thenReturn(Optional.of(viewerMember));

            // When/Then
            assertThatThrownBy(() -> customRoleService.getCustomRoles(
                    testOrganization.getId(), testUser.getId()))
                    .isInstanceOf(ForbiddenException.class);
        }
    }

    @Nested
    @DisplayName("Delete Role Tests")
    class DeleteRoleTests {

        @Test
        @DisplayName("should delete role")
        void deleteRole_ShouldSucceed() {
            // Given
            when(organizationRepository.findById(testOrganization.getId()))
                    .thenReturn(Optional.of(testOrganization));
            when(memberRepository.findByOrganization_IdAndUser_Id(testOrganization.getId(), testUser.getId()))
                    .thenReturn(Optional.of(ownerMember));
            when(userRepository.findById(testUser.getId()))
                    .thenReturn(Optional.of(testUser));
            when(customRoleRepository.findById(existingCustomRole.getId()))
                    .thenReturn(Optional.of(existingCustomRole));

            // When
            customRoleService.deleteCustomRole(
                    testOrganization.getId(), existingCustomRole.getId(), testUser.getId());

            // Then
            verify(customRoleRepository).delete(existingCustomRole);
        }

        @Test
        @DisplayName("should throw when role not found")
        void deleteRole_ShouldThrowWhenNotFound() {
            // Given
            UUID roleId = UUID.randomUUID();
            when(organizationRepository.findById(testOrganization.getId()))
                    .thenReturn(Optional.of(testOrganization));
            when(memberRepository.findByOrganization_IdAndUser_Id(testOrganization.getId(), testUser.getId()))
                    .thenReturn(Optional.of(ownerMember));
            when(userRepository.findById(testUser.getId()))
                    .thenReturn(Optional.of(testUser));
            when(customRoleRepository.findById(roleId))
                    .thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> customRoleService.deleteCustomRole(
                    testOrganization.getId(), roleId, testUser.getId()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
