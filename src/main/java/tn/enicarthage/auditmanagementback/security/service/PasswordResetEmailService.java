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
        message.setSubject("Demande de réinitialisation de mot de passe");
        message.setText(buildEmailBody(recipientName, resetLink));

        try {
            mailSender.send(message);
        } catch (MailException ex) {
            throw new PasswordResetEmailSendException("Échec de l'envoi de l'email de réinitialisation", ex);
        }
    }

    private String buildEmailBody(String recipientName, String resetLink) {
        String safeName = (recipientName == null || recipientName.isBlank()) ? "Utilisateur" : recipientName;
        return "Bonjour " + safeName + ",\n\n"
                + "Nous avons reçu une demande de réinitialisation de votre mot de passe.\n"
                + "Utilisez le lien ci-dessous pour définir un nouveau mot de passe :\n"
                + resetLink + "\n\n"
                + "Ce lien expirera dans " + resetTokenExpirationMinutes + " minutes.\n"
                + "Si vous n'avez pas effectué cette demande, veuillez ignorer cet email.\n\n"
                + "Cordialement,\n"
                + "L'équipe Audit Management";
    }
}