package com.asheef.talentflow.modules.ai.controller;

import com.asheef.talentflow.common.api.ApiResponse;
import com.asheef.talentflow.modules.ai.dto.request.AiChatRequest;
import com.asheef.talentflow.modules.ai.dto.request.GeminiRequest;
import com.asheef.talentflow.modules.ai.dto.response.AiChatResponse;
import com.asheef.talentflow.modules.ai.dto.response.client.InteractionResponse;
import com.asheef.talentflow.modules.ai.service.AiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
