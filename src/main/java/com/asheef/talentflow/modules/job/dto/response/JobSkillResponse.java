package com.asheef.talentflow.modules.job.dto.response;

import java.math.BigDecimal;

public record JobSkillResponse(
        Long id,
        Long jobId,
        Long skillId,
        String skillName,
        Boolean isMandatory,
        BigDecimal experienceYears
) {
}