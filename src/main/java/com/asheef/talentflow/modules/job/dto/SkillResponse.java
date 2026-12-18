package com.asheef.talentflow.modules.job.dto;

public record SkillResponse(
    Long id, 
    String skillName, 
    String skillCode, 
    String category, 
    Boolean isActive
) {
}
