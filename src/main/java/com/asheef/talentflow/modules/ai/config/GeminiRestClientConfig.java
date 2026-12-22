package com.asheef.talentflow.modules.ai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class GeminiRestClientConfig {

    private final GeminiProperties geminiProperties;

    public GeminiRestClientConfig(GeminiProperties geminiProperties) {
        this.geminiProperties = geminiProperties;
    }

    @Bean
    public RestClient restClient() {
        return RestClient.builder()
                .baseUrl(geminiProperties.baseUrl())
                .defaultHeader("x-goog-api-key", geminiProperties.apiKey())
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

}
