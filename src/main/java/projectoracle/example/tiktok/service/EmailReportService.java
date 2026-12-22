package projectoracle.example.tiktok.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailReportService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.host:}")
    private String host;

    @Value("${spring.mail.username:}")
    private String from;

    public EmailReportService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendReport(String recipient, String subject, String text) {
        if (host == null || host.isBlank()) {
            throw new IllegalStateException(
                    "Email is not configured. Set MAIL_HOST and other MAIL_* environment variables.");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(text);
        if (from != null && !from.isBlank()) {
            message.setFrom(from);
        }
        mailSender.send(message);
    }
}
