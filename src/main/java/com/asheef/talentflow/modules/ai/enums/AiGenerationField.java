package com.asheef.talentflow.modules.ai.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AiGenerationField {

    JOB_TITLE("Job Title"),
    DESCRIPTION("Job Description"),
    RESPONSIBILITIES("Responsibilities"),
    REQUIREMENTS("Requirements"),
    MANDATORY_SKILLS("Mandatory Skills"),
    OPTIONAL_SKILLS("Optional Skills");

    private final String label;
}