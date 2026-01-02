package com.growlyt.module.enterprise.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Team invitation response")
public class InvitationResponse {

    private UUID id;
    private String email;
    private String role;
    private String roleName;
    private String invitedBy;
    private String invitedByName;
    private Instant invitedAt;
    private Instant expiresAt;
    private String status;
    private String invitationLink;
    private String message;
}
