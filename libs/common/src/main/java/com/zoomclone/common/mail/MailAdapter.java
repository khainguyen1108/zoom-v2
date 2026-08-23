package com.zoomclone.common.mail;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.mail", name = "host")
public class MailAdapter {
    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.from}")
    private String fromEmail;

    public void send(String to, String title, String content) {
        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(title);
            helper.setText(content, true);
            helper.addInline("zoomLogo", new ClassPathResource("static/images/test.png"));
            javaMailSender.send(mimeMessage);
            log.info("[MailAdapter.send]: to={}, title={}", to, title);
        } catch (Exception e) {
            log.error("[MailAdapter.send]: to={}, title={}, error={}", to, title, e.getMessage(), e);
            throw new RuntimeException("cannot send mail", e);
        }
    }
}
