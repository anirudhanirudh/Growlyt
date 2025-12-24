package com.growlyt.module.website.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for reordering sections.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReorderSectionsRequest {

    @NotEmpty(message = "Section order is required")
    @Valid
    private List<SectionOrder> sectionOrder;

    /**
     * Section order item.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SectionOrder {
        @NotNull(message = "Section ID is required")
        private UUID id;

        @NotNull(message = "Sort order is required")
        private Integer sortOrder;
    }
}
