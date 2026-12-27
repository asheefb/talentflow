package com.asheef.talentflow.modules.ai.client;

import com.asheef.talentflow.modules.ai.config.GeminiProperties;
import com.asheef.talentflow.modules.ai.dto.request.GeminiRequest;
import com.asheef.talentflow.modules.ai.dto.response.client.InteractionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class GeminiApiClient {

    private final RestClient restClient;
    private final GeminiProperties geminiProperties;
    private final ObjectMapper objectMapper;

    public InteractionResponse generateContent(GeminiRequest request) {
        String rawResponse = restClient.post()
                .uri(geminiProperties.endpoint())
                .body(request)
                .retrieve()
                .body(String.class);

        System.out.println("RAW GEMINI RESPONSE:");
        System.out.println(rawResponse);

        InteractionResponse response =
                objectMapper.readValue(rawResponse, InteractionResponse.class);

        System.out.println("Total tokens: " + response.usage().totalTokens());

        System.out.println("Service tier: " + response.serviceTier());

        System.out.println("Input modality: " +
                response.usage().inputTokensByModality());

        System.out.println("Model output: " +
                response.steps().get(1).content().get(0).text());

        return objectMapper.readValue(
                rawResponse,
                InteractionResponse.class
        );

    }


}
