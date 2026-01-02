package com.growlyt.module.agency.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for bulk action.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkActionRequest {

    @NotBlank(message = "Action type is required")
    @Pattern(regexp = "^(apply_template|run_seo_audit|generate_reports|update_plan|pause_clients|resume_clients|send_notification|export_data)$",
             message = "Invalid action type")
    private String actionType;

    @NotEmpty(message = "At least one client ID is required")
    private List<UUID> clientIds;

    private Map<String, Object> parameters;
}
