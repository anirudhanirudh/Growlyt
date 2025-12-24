package com.growlyt.module.user.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.user.dto.ChangePasswordRequest;
import com.growlyt.module.user.dto.UpdateProfileRequest;
import com.growlyt.module.user.dto.UserProfileResponse;
import com.growlyt.module.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * REST controller for user profile operations.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile management APIs")
public class UserController {

    private final UserService userService;

    /**
     * Get current user's profile.
     */
    @GetMapping("/me")
    @Operation(summary = "Get profile", description = "Get current user's profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        UserProfileResponse response = userService.getProfile(principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Update current user's profile.
     */
    @PutMapping("/me")
    @Operation(summary = "Update profile", description = "Update current user's profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest request) {
        UserProfileResponse response = userService.updateProfile(principal.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Profile updated successfully"));
    }

    /**
     * Change current user's password.
     */
    @PutMapping("/me/password")
    @Operation(summary = "Change password", description = "Change current user's password")
    public ResponseEntity<ApiResponse<Map<String, String>>> changePassword(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ChangePasswordRequest request) {
        Map<String, String> response = userService.changePassword(principal.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Upload user avatar.
     */
    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload avatar", description = "Upload user avatar image")
    public ResponseEntity<ApiResponse<UserProfileResponse>> uploadAvatar(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("file") MultipartFile file) {
        UserProfileResponse response = userService.uploadAvatar(principal.getUserId(), file);
        return ResponseEntity.ok(ApiResponse.success(response, "Avatar uploaded successfully"));
    }

    /**
     * Delete user avatar.
     */
    @DeleteMapping("/me/avatar")
    @Operation(summary = "Delete avatar", description = "Delete user avatar")
    public ResponseEntity<ApiResponse<UserProfileResponse>> deleteAvatar(
            @AuthenticationPrincipal UserPrincipal principal) {
        UserProfileResponse response = userService.deleteAvatar(principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Avatar deleted successfully"));
    }
}
