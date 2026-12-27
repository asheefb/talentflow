package com.asheef.talentflow.modules.ai.repository;

import com.asheef.talentflow.modules.ai.entity.AiConversationMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiConversationMessageRepository extends JpaRepository<AiConversationMessage, Long> {
}
