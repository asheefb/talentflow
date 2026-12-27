package com.asheef.talentflow.modules.ai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.http.client.ClientHttpRequestFactory;

import java.time.Duration;

@Configuration
public class GeminiRestClientConfig {

    private final GeminiProperties geminiProperties;

    public GeminiRestClientConfig(GeminiProperties geminiProperties) {
        this.geminiProperties = geminiProperties;
    }

    @Bean
    public RestClient restClient() {
        HttpClientSettings clientSettings = HttpClientSettings.defaults()
                .withConnectTimeout(Duration.ofSeconds(5))
                .withReadTimeout(Duration.ofSeconds(300));

        ClientHttpRequestFactory requestFactory =
                ClientHttpRequestFactoryBuilder.detect().build(clientSettings);

        return RestClient.builder()
                .baseUrl(geminiProperties.baseUrl())
                .defaultHeader("x-goog-api-key", geminiProperties.apiKey())
                .defaultHeader("Content-Type", "application/json")
//                .defaultHeader("Api-Revision", "2026-05-20")
                .defaultHeader("Accept", "application/json")
                .requestFactory(requestFactory)
                .build();
    }

}
