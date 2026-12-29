package com.asheef.talentflow.modules.ai.projection;

import com.asheef.talentflow.modules.job.enums.EmploymentType;

public interface JobAiContextProjection {
    Long getJobId();

    String getRoleName();

    String getDepartmentName();

    Integer getExperienceMin();

    Integer getExperienceMax();

    EmploymentType getEmploymentType();

    String getLocation();

    String getDescription();

    String getResponsibilities();

    String getRequirements();
}
