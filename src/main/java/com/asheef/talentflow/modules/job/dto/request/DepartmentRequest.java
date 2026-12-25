package com.asheef.talentflow.modules.job.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentRequest(

        @NotBlank(message = "Department name is required")
        @Size(max = 150, message = "Department name cannot exceed 150 characters")
        String departmentName,

        @NotBlank(message = "Department code is required")
        @Size(max = 50, message = "Department code cannot exceed 50 characters")
        String departmentCode,

        String description
) {
}