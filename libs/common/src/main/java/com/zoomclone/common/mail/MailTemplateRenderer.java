package com.zoomclone.common.mail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailTemplateRenderer {
    private final SpringTemplateEngine templateEngine;

    public String createVerificationEmailHtml(String verificationCode) {
        Context context = new Context();
        context.setVariable("verificationCode", verificationCode);
        context.setVariable("expirationMinutes", 5);

        return templateEngine.process("verification-email-template", context);
    }
}
