package tn.enicarthage.auditmanagementback.security.service;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tn.enicarthage.auditmanagementback.security.exception.PasswordResetEmailSendException;
import tn.enicarthage.auditmanagementback.security.service.email.EmailTemplate;
import tn.enicarthage.auditmanagementback.security.service.email.TemplateEmailService;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class PasswordResetEmailService {

    private final TemplateEmailService templateEmailService;

    @Value("${application.security.password-reset.token-expiration-minutes:15}")
    private long resetTokenExpirationMinutes;

    @Value("${application.mail.brand-name:Audit Management}")
    private String brandName;

    public void sendPasswordResetEmail(String recipientEmail, String recipientName, String resetLink) {
        String safeName = (recipientName == null || recipientName.isBlank()) ? "Utilisateur" : recipientName;

        Map<String, Object> templateVariables = Map.of(
                "recipientName", safeName,
                "resetLink", resetLink,
                "expirationMinutes", resetTokenExpirationMinutes,
                "brandName", brandName
        );

        try {
            templateEmailService.sendHtmlEmail(
                    recipientEmail,
                    EmailTemplate.PASSWORD_RESET,
                    templateVariables,
                    buildPlainTextFallback(safeName, resetLink)
            );
        } catch (MessagingException | RuntimeException ex) {
            throw new PasswordResetEmailSendException("Echec de l'envoi de l'email de reinitialisation", ex);
        }
    }

    private String buildPlainTextFallback(String recipientName, String resetLink) {
        return "Bonjour " + recipientName + ",\n\n"
                + "Nous avons recu une demande de reinitialisation de votre mot de passe.\n"
                + "Utilisez le lien ci-dessous pour definir un nouveau mot de passe :\n"
                + resetLink + "\n\n"
                + "Ce lien expirera dans " + resetTokenExpirationMinutes + " minutes.\n"
                + "Si vous n'avez pas effectue cette demande, ignorez cet email.\n"
                + "Cordialement,\n"
                + "L'equipe " + brandName;
    }
}