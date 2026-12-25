package com.asheef.talentflow.modules.job.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;

public record JobSkillRequest(

        @NotNull(message = "Skill ID is required")
        Long skillId,

        @NotNull(message = "Mandatory status is required")
        Boolean isMandatory,

        @Min(value = 0, message = "Experience cannot be negative")
        BigDecimal experienceYears
) {
}