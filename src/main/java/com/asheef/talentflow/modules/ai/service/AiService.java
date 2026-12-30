package com.asheef.talentflow.modules.ai.service;

import com.asheef.talentflow.modules.ai.client.GeminiApiClient;
import com.asheef.talentflow.modules.ai.config.GeminiProperties;
import com.asheef.talentflow.modules.ai.dto.request.AiChatRequest;
import com.asheef.talentflow.modules.ai.dto.request.GeminiRequest;
import com.asheef.talentflow.modules.ai.dto.request.JdGenerationRequest;
import com.asheef.talentflow.modules.ai.dto.response.AiChatResponse;
import com.asheef.talentflow.modules.ai.dto.response.AiGenerationFieldResponse;
import com.asheef.talentflow.modules.ai.dto.response.JdGenerationResponse;
import com.asheef.talentflow.modules.ai.dto.response.client.InteractionContent;
import com.asheef.talentflow.modules.ai.dto.response.client.InteractionResponse;
import com.asheef.talentflow.modules.ai.entity.AiConversation;
import com.asheef.talentflow.modules.ai.entity.AiConversationMessage;
import com.asheef.talentflow.modules.ai.enums.AiGenerationField;
import com.asheef.talentflow.modules.ai.enums.AiMessageRole;
import com.asheef.talentflow.modules.ai.enums.AiReferenceType;
import com.asheef.talentflow.modules.ai.repository.AiConversationMessageRepository;
import com.asheef.talentflow.modules.ai.repository.AiConversationRepository;
import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.job.repository.JobMasterRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiService {

    private final GeminiApiClient geminiApiClient;
    private final AiConversationRepository aiConversationRepository;
    private final AiConversationMessageRepository aiConversationMessageRepository;
    private final GeminiProperties geminiProperties;
    private final JobMasterRepository jobMasterRepository;

    public InteractionResponse testGemini(GeminiRequest request) {
        return geminiApiClient.generateContent(request);
    }

    public AiChatResponse chat(AiChatRequest request) {

        GeminiRequest geminiRequest = new GeminiRequest(geminiProperties.model(), request.message());

        InteractionResponse response = geminiApiClient.generateContent(geminiRequest);

        String generatedText = response.steps().stream()
                .filter(step -> "model_output".equals(step.type()))
                .filter(step -> step.content() != null)
                .flatMap(step -> step.content().stream())
                .filter(content -> "text".equals(content.type()))
                .map(InteractionContent::text)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("\n"));

        if (generatedText.isBlank()) {
            throw new IllegalStateException("AI returned an empty response");
        }

        return new AiChatResponse(AiMessageRole.ASSISTANT, generatedText);
    }

    @Transactional
    public AiConversation getOrCreateConversation(LoginUser loginUser, AiReferenceType referenceType, Long referenceId) {
        Optional<AiConversation> conversation =
                aiConversationRepository.findByUser_IdAndReferenceTypeAndReferenceId(
                        loginUser.getId(), referenceType, referenceId);

        if (conversation.isEmpty()) {
            AiConversation aiConversation = new AiConversation(loginUser, referenceType, referenceId);
            aiConversationRepository.save(aiConversation);
            return aiConversation;
        }
        return conversation.get();
    }

    @Transactional(readOnly = true)
    public List<AiConversationMessage> getConversationHistory(Long conversationId, Long userId) {

        AiConversation conversation = aiConversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

        if (!conversation.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You are not authorized to access this conversation");
        }
        return aiConversationMessageRepository.findByConversation_IdOrderByCreatedAtAsc(conversationId);
    }

    @Transactional
    public AiConversationMessage saveUserMessage(Long conversationId, Long userId, String messageContent) {

        AiConversation conversation = validateConversation(conversationId, userId);

        AiConversationMessage message = new AiConversationMessage();
        message.setConversation(conversation);
        message.setRole(AiMessageRole.USER);
        message.setMessage(messageContent);
        return aiConversationMessageRepository.save(message);
    }

    @Transactional
    public AiConversationMessage saveAssistantMessage(Long conversationId, Long userId, String messageContent) {
        AiConversation conversation = validateConversation(conversationId, userId);

        AiConversationMessage message = new AiConversationMessage();
        message.setConversation(conversation);
        message.setRole(AiMessageRole.ASSISTANT);
        message.setMessage(messageContent);
        return aiConversationMessageRepository.save(message);
    }

    private AiConversation validateConversation(Long conversationId, Long userId) {
        AiConversation conversation = aiConversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

        if (!conversation.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You are not authorized to access this conversation");
        }

        return conversation;
    }

    public List<AiGenerationFieldResponse> getGenerationAiLabels() {
        return Arrays.stream(AiGenerationField.values())
                .map(field -> new AiGenerationFieldResponse(field.name(), field.getLabel()))
                .toList();
    }

    public JdGenerationResponse generateJd(Long jobId, JdGenerationRequest request) {

        if (!jobMasterRepository.existsById(jobId)) {
            throw new NoSuchElementException("Invalid Job Id");
        }



        return null;
    }
}
