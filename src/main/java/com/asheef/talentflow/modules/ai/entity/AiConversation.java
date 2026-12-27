package com.asheef.talentflow.modules.ai.entity;

import com.asheef.talentflow.modules.ai.enums.AiReferenceType;
import com.asheef.talentflow.modules.auth.entity.LoginUser;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ai_conversations", uniqueConstraints = {
        @UniqueConstraint(name = "uk_ai_conversation_user_reference",
                columnNames = {"user_id", "reference_type", "reference_id"})
})
@Getter
@Setter
@NoArgsConstructor
public class AiConversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private LoginUser user;

    @Enumerated(EnumType.STRING)
    @Column(name = "reference_type", nullable = false, length = 30)
    private AiReferenceType referenceType;

    @Column(name = "reference_id", nullable = false)
    private Long referenceId;

    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AiConversationMessage> messages = new ArrayList<>();

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public AiConversation(LoginUser user, AiReferenceType referenceType, Long referenceId) {
        this.user = user;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
    }
}