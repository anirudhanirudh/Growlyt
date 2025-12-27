package com.growlyt.module.user.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.common.storage.MinioService;
import com.growlyt.module.auth.repository.SessionRepository;
import com.growlyt.module.auth.service.EmailService;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.dto.ChangePasswordRequest;
import com.growlyt.module.user.dto.UpdateProfileRequest;
import com.growlyt.module.user.dto.UserProfileResponse;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for user management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final SessionRepository sessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final MinioService minioService;
    private final AuditService auditService;
    private final EmailService emailService;

    /**
     * Find user by email.
     */
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    /**
     * Get current user's profile.
     */
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        List<OrganizationMember> memberships = organizationMemberRepository.findByUser_Id(userId);

        return buildProfileResponse(user, memberships);
    }

    /**
     * Update current user's profile.
     */
    @Transactional
    public UserProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Update fields if provided
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName().trim());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName().trim());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone().trim());
        }
        if (request.getPreferences() != null) {
            // Merge preferences
            Map<String, Object> prefs = user.getPreferences();
            prefs.putAll(request.getPreferences());
            user.setPreferences(prefs);
        }

        user = userRepository.save(user);

        // Audit log
        auditService.logAsync("User", userId, "UPDATE", null,
                Map.of("fields", "profile"));

        List<OrganizationMember> memberships = organizationMemberRepository.findByUser_Id(userId);
        return buildProfileResponse(user, memberships);
    }

    /**
     * Change user's password.
     */
    @Transactional
    public Map<String, String> changePassword(UUID userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new ValidationException("Current password is incorrect");
        }

        // Validate new password matches confirmation
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new ValidationException("New passwords do not match");
        }

        // Check new password is different from current
        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new ValidationException("New password must be different from current password");
        }

        // Update password
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordChangedAt(Instant.now());
        userRepository.save(user);

        // Revoke all sessions except current (security measure)
        sessionRepository.revokeAllByUserId(userId, Instant.now());

        // Send notification email
        emailService.sendPasswordChangedNotification(user.getEmail(), user.getFirstName());

        // Audit log
        auditService.logAsync("User", userId, "UPDATE", null,
                Map.of("fields", "password"));

        log.info("Password changed for user: {}", userId);

        return Map.of("message", "Password changed successfully. Please login again.");
    }

    /**
     * Upload user avatar.
     */
    @Transactional
    public UserProfileResponse uploadAvatar(UUID userId, MultipartFile file) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Validate file
        if (file.isEmpty()) {
            throw new ValidationException("File is required");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new ValidationException("File must be an image");
        }

        long maxSize = 5 * 1024 * 1024; // 5MB
        if (file.getSize() > maxSize) {
            throw new ValidationException("File size must be less than 5MB");
        }

        try {
            // Upload to MinIO
            String objectName = String.format("avatars/%s/%s", userId, file.getOriginalFilename());
            String bucketName = minioService.getAssetsBucket();
            String uploadedPath = minioService.uploadFile(bucketName, objectName, file);

            // Delete old avatar if exists
            if (user.getAvatarUrl() != null && user.getAvatarUrl().contains(bucketName)) {
                try {
                    // Extract old object path from URL
                    int bucketIndex = user.getAvatarUrl().indexOf(bucketName);
                    if (bucketIndex >= 0) {
                        String oldObject = user.getAvatarUrl().substring(bucketIndex + bucketName.length() + 1);
                        minioService.deleteFile(bucketName, oldObject);
                    }
                } catch (Exception e) {
                    log.warn("Failed to delete old avatar: {}", e.getMessage());
                }
            }

            // Build the public URL for the avatar
            String avatarUrl = minioService.getPublicUrl(bucketName, uploadedPath);
            user.setAvatarUrl(avatarUrl);
            user = userRepository.save(user);

            // Audit log
            auditService.logAsync("User", userId, "UPDATE", null,
                    Map.of("fields", "avatar"));

            List<OrganizationMember> memberships = organizationMemberRepository.findByUser_Id(userId);
            return buildProfileResponse(user, memberships);

        } catch (Exception e) {
            log.error("Failed to upload avatar: {}", e.getMessage(), e);
            throw new BusinessException("UPLOAD_FAILED", "Failed to upload avatar");
        }
    }

    /**
     * Delete user avatar.
     */
    @Transactional
    public UserProfileResponse deleteAvatar(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        String bucketName = minioService.getAssetsBucket();
        if (user.getAvatarUrl() != null && user.getAvatarUrl().contains(bucketName)) {
            try {
                // Extract object path from URL
                int bucketIndex = user.getAvatarUrl().indexOf(bucketName);
                if (bucketIndex >= 0) {
                    String objectName = user.getAvatarUrl().substring(bucketIndex + bucketName.length() + 1);
                    minioService.deleteFile(bucketName, objectName);
                }
            } catch (Exception e) {
                log.warn("Failed to delete avatar file: {}", e.getMessage());
            }
        }

        user.setAvatarUrl(null);
        user = userRepository.save(user);

        // Audit log
        auditService.logAsync("User", userId, "UPDATE", null,
                Map.of("fields", "avatar_deleted"));

        List<OrganizationMember> memberships = organizationMemberRepository.findByUser_Id(userId);
        return buildProfileResponse(user, memberships);
    }

    /**
     * Build user profile response from user and memberships.
     */
    private UserProfileResponse buildProfileResponse(User user, List<OrganizationMember> memberships) {
        List<UserProfileResponse.OrganizationMembershipInfo> orgInfos = memberships.stream()
                .map(m -> UserProfileResponse.OrganizationMembershipInfo.builder()
                        .id(m.getOrganization().getId())
                        .name(m.getOrganization().getName())
                        .slug(m.getOrganization().getSlug())
                        .role(m.getRole().getName())
                        .isPrimary(m.getIsPrimary())
                        .permissions(m.getRole().getPermissions())
                        .build())
                .collect(Collectors.toList());

        return UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .avatarUrl(user.getAvatarUrl())
                .phone(user.getPhone())
                .status(user.getStatus().name())
                .emailVerifiedAt(user.getEmailVerifiedAt())
                .lastLoginAt(user.getLastLoginAt())
                .loginCount(user.getLoginCount())
                .preferences(user.getPreferences())
                .organizations(orgInfos)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
