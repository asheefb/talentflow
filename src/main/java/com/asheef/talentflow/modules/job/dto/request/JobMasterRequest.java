package com.asheef.talentflow.modules.job.dto.request;

import com.asheef.talentflow.modules.job.enums.EmploymentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record JobMasterRequest(

        @NotNull(message = "Role ID is required")
        Long roleId,

        @NotNull(message = "Department ID is required")
        Long departmentId,

        String description,

        String responsibilities,

        String requirements,

        @NotNull(message = "Experience minimum is required")
        @Min(value = 0, message = "Experience minimum cannot be negative")
        Integer experienceMin,

        @Min(value = 0, message = "Experience maximum cannot be negative")
        Integer experienceMax,

        @NotNull(message = "Employment type is required")
        EmploymentType employmentType,

        @Size(max = 255, message = "Location cannot exceed 255 characters")
        String location
) {
}