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
 * Request DTO for reordering pages.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReorderPagesRequest {

    @NotEmpty(message = "Page order is required")
    @Valid
    private List<PageOrder> pageOrder;

    /**
     * Page order item.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PageOrder {
        @NotNull(message = "Page ID is required")
        private UUID id;

        @NotNull(message = "Sort order is required")
        private Integer sortOrder;

        // Optional: parent change during reorder
        private UUID parentId;
    }
}
