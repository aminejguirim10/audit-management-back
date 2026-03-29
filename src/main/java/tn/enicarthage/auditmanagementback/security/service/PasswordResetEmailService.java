package tn.enicarthage.auditmanagementback.security.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import tn.enicarthage.auditmanagementback.security.exception.PasswordResetEmailSendException;

@Service
@RequiredArgsConstructor
public class PasswordResetEmailService {

    private final JavaMailSender mailSender;

    @Value("${application.mail.from:${spring.mail.usernameZZ}}")
    private String fromEmail;

    @Value("${application.security.password-reset.token-expiration-minutes:15}")
    private long resetTokenExpirationMinutes;

    public void sendPasswordResetEmail(String recipientEmail, String recipientName, String resetLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(recipientEmail);
        message.setSubject("Password Reset Request");
        message.setText(buildEmailBody(recipientName, resetLink));

        try {
            mailSender.send(message);
        } catch (MailException ex) {
            throw new PasswordResetEmailSendException("Failed to send password reset email", ex);
        }
    }

    private String buildEmailBody(String recipientName, String resetLink) {
        String safeName = (recipientName == null || recipientName.isBlank()) ? "User" : recipientName;
        return "Hello " + safeName + ",\n\n"
                + "We received a request to reset your password.\n"
                + "Use the link below to set a new password:\n"
                + resetLink + "\n\n"
                + "This link will expire in " + resetTokenExpirationMinutes + " minutes.\n"
                + "If you did not request this reset, please ignore this email.\n\n"
                + "Best regards,\n"
                + "Audit Management Team";
    }
}