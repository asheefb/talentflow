package com.asheef.talentflow.modules.ai.dto.request;

import com.asheef.talentflow.modules.ai.enums.AiGenerationField;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Setter
@Getter
public class JdGenerationRequest {

    @NotEmpty(message = "Fields should not be Empty")
    private Set<AiGenerationField> fields;

    private String additionalInstructions;
}
