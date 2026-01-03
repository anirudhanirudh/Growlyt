package com.growlyt.module.agency.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Request DTO for updating an existing client.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateClientRequest {

    @Size(min = 2, max = 255, message = "Client name must be between 2 and 255 characters")
    private String name;

    @Size(max = 100, message = "Slug must be at most 100 characters")
    @Pattern(regexp = "^[a-z0-9-]+$", message = "Slug must contain only lowercase letters, numbers, and hyphens")
    private String slug;

    @Pattern(regexp = "^(starter|professional|enterprise)$", message = "Plan must be starter, professional, or enterprise")
    private String plan;

    @Pattern(regexp = "^(active|paused|churned)$", message = "Status must be active, paused, or churned")
    private String status;

    @DecimalMin(value = "0.00", message = "Monthly fee must be non-negative")
    @DecimalMax(value = "99999.99", message = "Monthly fee must be at most 99999.99")
    private BigDecimal monthlyFee;

    @Min(value = 1, message = "Seats allocated must be at least 1")
    @Max(value = 100, message = "Seats allocated must be at most 100")
    private Integer seatsAllocated;

    @Size(max = 2000, message = "Notes must be at most 2000 characters")
    private String notes;

    private List<@Size(max = 50, message = "Tag must be at most 50 characters") String> tags;
}
