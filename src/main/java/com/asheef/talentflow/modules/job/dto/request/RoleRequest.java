package com.asheef.talentflow.modules.job.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoleRequest(

        @NotBlank(message = "Role name is required")
        @Size(max = 150, message = "Role name cannot exceed 150 characters")
        String roleName,

        @NotBlank(message = "Role code is required")
        @Size(max = 50, message = "Role code cannot exceed 50 characters")
        String roleCode,

        String description
) {
}