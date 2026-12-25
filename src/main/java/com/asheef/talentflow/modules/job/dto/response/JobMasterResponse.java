package com.asheef.talentflow.modules.job.dto.response;

import com.asheef.talentflow.modules.job.enums.EmploymentType;
import com.asheef.talentflow.modules.job.enums.JobStatus;

public record JobMasterResponse(
        Long id,
        Long roleId,
        String roleName,
        Long departmentId,
        String departmentName,
        String description,
        String responsibilities,
        String requirements,
        Integer experienceMin,
        Integer experienceMax,
        EmploymentType employmentType,
        String location,
        JobStatus status
) {
}