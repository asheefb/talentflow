package com.asheef.talentflow.common.service.impl;

import jakarta.mail.BodyPart;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

    @Mock
    private JavaMailSender javaMailSender;

    @InjectMocks
    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(emailService, "from", "sender@example.com");
    }

    @Test
    void shouldSendPlainMail() {

        String email = "test@example.com";
        String subject = "Test Email";
        String body = "Hello from TalentFlow";

        emailService.sendPlainMail(email, subject, body);

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(javaMailSender, times(1)).send(captor.capture());

        SimpleMailMessage sentMail = captor.getValue();

        assertEquals("sender@example.com", sentMail.getFrom());
        assertEquals(email, sentMail.getTo()[0]);
        assertEquals(subject, sentMail.getSubject());
        assertEquals(body, sentMail.getText());
    }

    @Test
    void shouldSendHtmlMail() throws Exception {

        String email = "test@example.com";
        String subject = "TalentFlow Verification";
        String body = "<h1>Welcome to TalentFlow</h1>";

        when(javaMailSender.createMimeMessage())
                .thenReturn(new MimeMessage((Session) null));

        emailService.sendHtmlMail(email, subject, body);

        ArgumentCaptor<MimeMessage> captor =
                ArgumentCaptor.forClass(MimeMessage.class);

        verify(javaMailSender, times(1)).send(captor.capture());

        MimeMessage sentMail = captor.getValue();

        assertEquals("sender@example.com", sentMail.getFrom()[0].toString());
        assertEquals(email, sentMail.getAllRecipients()[0].toString());
        assertEquals(subject, sentMail.getSubject());

        Multipart outerMultipart = (Multipart) sentMail.getContent();

        BodyPart firstPart = outerMultipart.getBodyPart(0);

        Multipart innerMultipart = (Multipart) firstPart.getContent();

        BodyPart htmlPart = innerMultipart.getBodyPart(0);

        String htmlContent = htmlPart.getContent().toString();

        assertTrue(htmlContent.contains(body));
    }

    @Test
    void shouldThrowExceptionWhenPlainMailSendingFails() {

        doThrow(new MailSendException("SMTP server unavailable"))
                .when(javaMailSender)
                .send(any(SimpleMailMessage.class));

        assertThrows(MailSendException.class, () ->
                emailService.sendPlainMail(
                        "test@example.com",
                        "Test Email",
                        "Test Body"
                ));
    }

    @Test
    void shouldThrowExceptionWhenHtmlMailSendingFails() {

        when(javaMailSender.createMimeMessage())
                .thenReturn(new MimeMessage((Session) null));

        doThrow(new MailSendException("SMTP server unavailable"))
                .when(javaMailSender)
                .send(any(MimeMessage.class));

        assertThrows(MailSendException.class, () ->
                emailService.sendHtmlMail(
                        "test@example.com",
                        "Test Email",
                        "<h1>Test Body</h1>"
                ));
    }
}