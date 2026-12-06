package com.asheef.talentflow.common.service;

import jakarta.mail.MessagingException;

public interface EmailService {

    void sendPlainMail(String email, String subject, String body);

    void sendHtmlMail(String email, String subject, String body) throws MessagingException;
}
