package com.asheef.talentflow.modules.ai.repository;

import com.asheef.talentflow.modules.ai.entity.AiConversationMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiConversationMessageRepository extends JpaRepository<AiConversationMessage, Long> {

    List<AiConversationMessage> findByConversation_IdOrderByCreatedAtAsc(Long conversationId);
}
