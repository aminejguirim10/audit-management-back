package tn.enicarthage.auditmanagementback.security.service.email;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EmailTemplate {
    PASSWORD_RESET("emails/password-reset", "Demande de réinitialisation de mot de passe"),
    NEW_AUDIT_ASSIGNED("emails/new-audit-assigned", "Nouvel audit assigné"),
    AUDIT_COMPLETED("emails/audit-completed", "Audit terminé et soumis"),
    WELCOME("emails/welcome", "Bienvenue sur la plateforme AuditManagement");

    private final String templatePath;
    private final String subject;
}
