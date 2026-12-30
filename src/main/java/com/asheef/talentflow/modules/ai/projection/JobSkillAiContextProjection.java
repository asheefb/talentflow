package com.asheef.talentflow.modules.ai.projection;

import java.math.BigDecimal;

public interface JobSkillAiContextProjection {

    String getSkillName();

    Boolean getIsMandatory();

    BigDecimal getExperienceYears();
}