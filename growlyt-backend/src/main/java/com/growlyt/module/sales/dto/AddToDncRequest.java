package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for adding to DNC list.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddToDncRequest {
    private String phone;
    private String email;
    private String source;
}
