package com.monitor.docker_monitor.service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailService {
    private final JavaMailSender mailSender;

    @Value("${alert.email.to}")
    private String[] receiverEmails;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendAlert(String subject, String body) {

        try {

            SimpleMailMessage message =
                    new SimpleMailMessage();

            message.setTo(receiverEmails);

            message.setSubject(subject);

            message.setText(body);

            mailSender.send(message);

            log.info(
                    "Alert Email Sent Successfully To {}",
                    String.join(", ", receiverEmails)
            );

        } catch (Exception e) {

            log.error(
                    "Failed To Send Email",
                    e
            );
        }
    }
}
