package com.asheef.talentflow.modules.job.dto;

public record DepartmentResponse(
        Long id,
        String departmentName,
        String departmentCode,
        String description,
        Boolean isActive
) {
}