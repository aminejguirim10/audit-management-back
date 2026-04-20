package tn.enicarthage.auditmanagementback.security.service.email;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EmailTemplate {
    PASSWORD_RESET("emails/password-reset", "Demande de reinitialisation de mot de passe");

    private final String templatePath;
    private final String subject;
}
