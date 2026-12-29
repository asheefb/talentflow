package com.asheef.talentflow.modules.ai.dto.response;

import com.asheef.talentflow.modules.ai.dto.SkillSuggestion;

import java.util.List;

public record JdGenerationResponse(
        Long jobId,
        String jobTitle,
        String description,
        List<String> responsibilities,
        List<String> requirements,
        List<SkillSuggestion> mandatorySkills,
        List<SkillSuggestion> optionalSkills
) {
}
