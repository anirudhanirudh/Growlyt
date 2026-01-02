package com.growlyt.module.enterprise.service;

import com.growlyt.common.exception.*;
import com.growlyt.module.enterprise.dto.*;
import com.growlyt.module.enterprise.entity.*;
import com.growlyt.module.enterprise.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for custom role management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomRoleService {

    private final CustomRoleRepository customRoleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final PermissionCategoryRepository permissionCategoryRepository;
    private final PermissionRepository permissionRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final EnterpriseAuditService auditService;

    /**
     * Get all custom roles for organization.
     */
    @Transactional(readOnly = true)
    public List<CustomRoleResponse> getCustomRoles(UUID organizationId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, "team.view");

        List<CustomRole> roles = customRoleRepository.findByOrganizationIdWithPermissions(organizationId);

        return roles.stream()
                .map(this::mapToCustomRoleResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get single custom role.
     */
    @Transactional(readOnly = true)
    public CustomRoleResponse getCustomRole(UUID organizationId, UUID roleId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, "team.view");

        CustomRole role = customRoleRepository.findByIdWithPermissions(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("CustomRole", "id", roleId));

        if (!role.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Role does not belong to this organization");
        }

        return mapToCustomRoleResponse(role);
    }

    /**
     * Create a new custom role.
     */
    @Transactional
    public CustomRoleResponse createCustomRole(UUID organizationId, CustomRoleRequest request, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "team.manage");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Check if name already exists
        if (customRoleRepository.existsByOrganization_IdAndName(organizationId, request.getName())) {
            throw new ConflictException("A role with this name already exists");
        }

        // Check role limit
        long roleCount = customRoleRepository.countByOrganization_Id(organizationId);
        if (roleCount >= 20) { // Limit to 20 custom roles
            throw new BusinessException("ROLE_LIMIT_REACHED", "Maximum number of custom roles reached");
        }

        CustomRole role = CustomRole.builder()
                .organization(org)
                .name(request.getName().trim())
                .description(request.getDescription())
                .baseRole(request.getBaseRole())
                .createdBy(user)
                .isActive(true)
                .build();

        role = customRoleRepository.save(role);

        // Add permissions
        if (request.getPermissions() != null) {
            for (Map.Entry<String, Boolean> entry : request.getPermissions().entrySet()) {
                RolePermission permission = RolePermission.builder()
                        .customRole(role)
                        .permission(entry.getKey())
                        .granted(entry.getValue())
                        .build();
                rolePermissionRepository.save(permission);
            }
        }

        auditService.logAction(org, user, "role.create", "CustomRole", role.getId(),
                role.getName(), Map.of("baseRole", request.getBaseRole() != null ? request.getBaseRole() : "none"));

        log.info("Custom role {} created for organization {}", role.getId(), organizationId);

        return getCustomRole(organizationId, role.getId(), userId);
    }

    /**
     * Update custom role.
     */
    @Transactional
    public CustomRoleResponse updateCustomRole(UUID organizationId, UUID roleId, CustomRoleRequest request, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "team.manage");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        CustomRole role = customRoleRepository.findByIdWithPermissions(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("CustomRole", "id", roleId));

        if (!role.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Role does not belong to this organization");
        }

        // Check name uniqueness if changed
        if (!role.getName().equals(request.getName()) &&
            customRoleRepository.existsByOrganization_IdAndName(organizationId, request.getName())) {
            throw new ConflictException("A role with this name already exists");
        }

        role.setName(request.getName().trim());
        role.setDescription(request.getDescription());
        role.setBaseRole(request.getBaseRole());

        // Update permissions
        if (request.getPermissions() != null) {
            rolePermissionRepository.deleteByCustomRoleId(roleId);
            for (Map.Entry<String, Boolean> entry : request.getPermissions().entrySet()) {
                RolePermission permission = RolePermission.builder()
                        .customRole(role)
                        .permission(entry.getKey())
                        .granted(entry.getValue())
                        .build();
                rolePermissionRepository.save(permission);
            }
        }

        role = customRoleRepository.save(role);

        auditService.logAction(org, user, "role.update", "CustomRole", role.getId(),
                role.getName(), null);

        return getCustomRole(organizationId, role.getId(), userId);
    }

    /**
     * Delete custom role.
     */
    @Transactional
    public void deleteCustomRole(UUID organizationId, UUID roleId, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "team.manage");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        CustomRole role = customRoleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("CustomRole", "id", roleId));

        if (!role.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Role does not belong to this organization");
        }

        // Check if role is in use
        // This would need a query to check if any members have this custom role

        String roleName = role.getName();
        customRoleRepository.delete(role);

        auditService.logAction(org, user, "role.delete", "CustomRole", roleId,
                roleName, null);

        log.info("Custom role {} deleted from organization {}", roleId, organizationId);
    }

    /**
     * Get all available permissions.
     */
    @Transactional(readOnly = true)
    public List<PermissionResponse> getPermissions(UUID organizationId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, "team.view");

        List<PermissionCategory> categories = permissionCategoryRepository.findAllWithPermissions();

        return categories.stream()
                .map(cat -> PermissionResponse.builder()
                        .id(cat.getId())
                        .category(cat.getCategory())
                        .displayName(cat.getDisplayName())
                        .description(cat.getDescription())
                        .permissions(cat.getPermissions().stream()
                                .map(p -> PermissionResponse.PermissionItem.builder()
                                        .code(p.getCode())
                                        .displayName(p.getDisplayName())
                                        .description(p.getDescription())
                                        .isSensitive(p.getIsSensitive())
                                        .build())
                                .collect(Collectors.toList()))
                        .build())
                .collect(Collectors.toList());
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

    private CustomRoleResponse mapToCustomRoleResponse(CustomRole role) {
        List<String> permissions = role.getPermissions().stream()
                .filter(RolePermission::getGranted)
                .map(RolePermission::getPermission)
                .collect(Collectors.toList());

        Map<String, Boolean> permissionMap = role.getPermissions().stream()
                .collect(Collectors.toMap(
                        RolePermission::getPermission,
                        RolePermission::getGranted,
                        (a, b) -> a
                ));

        return CustomRoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .baseRole(role.getBaseRole())
                .permissions(permissions)
                .permissionMap(permissionMap)
                .permissionCount(permissions.size())
                .isActive(role.getIsActive())
                .createdAt(role.getCreatedAt())
                .updatedAt(role.getUpdatedAt())
                .createdByName(role.getCreatedBy() != null ? role.getCreatedBy().getFullName() : null)
                .build();
    }
}
