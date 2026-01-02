package com.growlyt.module.enterprise.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Team members list with pending invitations")
public class TeamMembersListResponse {

    private List<TeamMemberResponse> items;
    private List<InvitationResponse> pendingInvitations;
    private Summary summary;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Summary {
        private int totalMembers;
        private int activeMembers;
        private int pendingInvitations;
        private int seatLimit;
        private int seatsUsed;
    }
}
