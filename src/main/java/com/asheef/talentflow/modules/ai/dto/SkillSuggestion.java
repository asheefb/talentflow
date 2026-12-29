package com.asheef.talentflow.modules.ai.dto;

import java.math.BigDecimal;

public record SkillSuggestion(
        String skillName,
        BigDecimal experienceYears
) {
}
