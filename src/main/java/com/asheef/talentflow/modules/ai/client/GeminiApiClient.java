package com.asheef.talentflow.modules.ai.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class GeminiApiClient {

    private final RestClient restClient;


}
