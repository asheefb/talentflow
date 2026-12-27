package com.asheef.talentflow.modules.ai.repository;

import com.asheef.talentflow.modules.ai.entity.AiConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AiConversationRepository extends JpaRepository<AiConversation, Long> {

    Optional<AiConversation> findByUser_IdReferenceTypeReferenceId(Long userId, String referenceType, Long referenceId);
}
