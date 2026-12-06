package com.asheef.talentflow.common.service.impl;

import com.asheef.talentflow.common.service.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EmailServiceIntegrationTest {

    @Autowired
    private EmailService emailService;

    @Value("${test.mail.recipient}")
    private String recipient;

    @Test
    void shouldSendActualEmail() {

        emailService.sendPlainMail(
                recipient,
                "TalentFlow SMTP Integration Test",
                "Congratulations! TalentFlow successfully sent an email using Gmail SMTP."
        );
    }
}