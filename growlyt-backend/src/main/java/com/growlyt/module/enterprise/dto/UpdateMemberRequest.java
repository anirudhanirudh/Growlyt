package com.growlyt.module.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to update team member")
public class UpdateMemberRequest {

    @Schema(description = "New system role ID")
    private UUID roleId;

    @Schema(description = "New custom role ID")
    private UUID customRoleId;
}
