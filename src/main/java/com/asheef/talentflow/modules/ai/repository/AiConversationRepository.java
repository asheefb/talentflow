package com.asheef.talentflow.modules.ai.repository;

import com.asheef.talentflow.modules.ai.entity.AiConversation;
import com.asheef.talentflow.modules.ai.enums.AiReferenceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AiConversationRepository extends JpaRepository<AiConversation, Long> {

    Optional<AiConversation> findByUser_IdAndReferenceTypeAndReferenceId(
            Long userId,
            AiReferenceType referenceType,
            Long referenceId
    );
}
