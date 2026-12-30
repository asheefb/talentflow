package com.asheef.talentflow.modules.ai.controller;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.modules.ai.dto.request.AiChatRequest;
import com.asheef.talentflow.modules.ai.dto.request.GeminiRequest;
import com.asheef.talentflow.modules.ai.dto.request.JdGenerationRequest;
import com.asheef.talentflow.modules.ai.dto.response.AiChatResponse;
import com.asheef.talentflow.modules.ai.dto.response.AiGenerationFieldResponse;
import com.asheef.talentflow.modules.ai.dto.response.JdGenerationResponse;
import com.asheef.talentflow.modules.ai.dto.response.client.InteractionResponse;
import com.asheef.talentflow.modules.ai.enums.AiGenerationField;
import com.asheef.talentflow.modules.ai.service.AiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping
    public InteractionResponse testGemini(@RequestBody @Valid GeminiRequest request) {
        return aiService.testGemini(request);
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<AiChatResponse>> chat(@Valid @RequestBody AiChatRequest request) {

        return ResponseEntity.ok(ApiResponse.ok(aiService.chat(request)));
    }

    @GetMapping("/generation-labels")
    public ResponseEntity<ApiResponse<List<AiGenerationFieldResponse>>> getGenerationAiLabels() {

        return ResponseEntity.ok(ApiResponse.ok(aiService.getGenerationAiLabels()));
    }

    @PostMapping("jobs/{jobId}/generate-jd")
    public ApiResponse<JdGenerationResponse> generateJd(@PathVariable Long jobId, @RequestBody @Valid JdGenerationRequest request) {
        return ApiResponse.ok(aiService.generateJd(jobId,request));
    }
}
