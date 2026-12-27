package com.asheef.talentflow.modules.ai.service;

import com.asheef.talentflow.modules.ai.client.GeminiApiClient;
import com.asheef.talentflow.modules.ai.dto.request.GeminiRequest;
import com.asheef.talentflow.modules.ai.dto.response.client.InteractionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiService {

    private final GeminiApiClient geminiApiClient;

    public InteractionResponse testGemini(GeminiRequest request) {
        return geminiApiClient.generateContent(request);
    }
}
