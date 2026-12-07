

| Option | Technology | Advantages | Disadvantages |
|---|---|---|---|
| SMTP | Gmail SMTP | Easy to understand and implement | Sending limits |
| SMTP | Outlook SMTP | Similar SMTP integration | Provider restrictions |
| Email API | SendGrid | Developer-friendly API | External account/API key |
| Email API | Amazon SES | Scalable, production-oriented | AWS configuration |
| Email API | Resend | Simple developer experience | External account/API key |
| Local testing | MailHog | Captures emails without sending them externally | Development/testing only |


**Phase 1 — SMTP**
- Spring Boot Starter Mail
- JavaMailSender
- SMTP configuration
- Plain-text emails
- HTML emails
- Attachments

**Phase 2 — Email templates**
- Thymeleaf
- Dynamic email templates
- OTP email template
- Recruitment notification templates

**Phase 3 — Production-oriented email delivery**
- Email API integration
- Provider abstraction
- Async email sending
- Retry mechanisms
- Failure handling

**Phase 4 — Testing**
- MailHog
- Mock email sender
- Integration testing
