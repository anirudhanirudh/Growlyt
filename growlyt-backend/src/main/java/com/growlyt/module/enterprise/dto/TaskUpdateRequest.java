package com.growlyt.module.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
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
@Schema(description = "Task update request")
public class TaskUpdateRequest {

    @Size(max = 255, message = "Title must be at most 255 characters")
    @Schema(description = "Task title")
    private String title;

    @Size(max = 5000, message = "Description must be at most 5000 characters")
    @Schema(description = "Task description")
    private String description;

    @Schema(description = "User ID to assign the task to")
    private UUID assignedTo;

    @Schema(description = "Due date")
    private Instant dueDate;

    @Schema(description = "Task priority")
    private String priority;

    @Schema(description = "Task status")
    private String status;
}
