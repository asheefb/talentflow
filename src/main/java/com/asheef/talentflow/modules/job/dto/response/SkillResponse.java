package com.asheef.talentflow.modules.job.dto.response;

public record SkillResponse(
    Long id, 
    String skillName, 
    String skillCode, 
    String category, 
    Boolean isActive
) {
}
