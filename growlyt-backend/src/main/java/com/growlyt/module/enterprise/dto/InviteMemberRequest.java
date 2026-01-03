package com.growlyt.module.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to invite a team member")
public class InviteMemberRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email is required")
    @Schema(description = "Email address to invite", example = "newuser@company.com")
    private String email;

    @Schema(description = "System role ID (mutually exclusive with customRoleId)")
    private UUID roleId;

    @Schema(description = "Custom role ID (mutually exclusive with roleId)")
    private UUID customRoleId;

    @Schema(description = "Send invitation email", defaultValue = "true")
    @Builder.Default
    private boolean sendInvitationEmail = true;

    @Schema(description = "Custom message to include in invitation email")
    private String message;
}
