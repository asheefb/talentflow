CREATE TABLE ai_conversations (id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    reference_type VARCHAR(30) NOT NULL,
    reference_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    CONSTRAINT uk_ai_conversation_user_reference UNIQUE (user_id, reference_type, reference_id),

    CONSTRAINT fk_ai_conversation_user FOREIGN KEY (user_id) REFERENCES login_users(id)
);

CREATE TABLE ai_conversation_messages (id BIGINT NOT NULL AUTO_INCREMENT,
    conversation_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    message LONGTEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    INDEX idx_ai_messages_conversation (conversation_id, created_at),

    CONSTRAINT chk_ai_message_role CHECK (role IN ('USER', 'ASSISTANT')),

    CONSTRAINT fk_ai_message_conversation FOREIGN KEY (conversation_id)
        REFERENCES ai_conversations(id) ON DELETE CASCADE
);