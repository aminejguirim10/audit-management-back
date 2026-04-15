package tn.enicarthage.auditmanagementback.dto.CorrectiveAction;

import java.time.LocalDate;
import java.util.List;

public record AuditCorrectiveActionsDto(
        Long auditId,
        String auditTitle,
        LocalDate dateDebut,
        LocalDate dateFin,
        String auditeurName,
        String typeAuditName,
        List<CorrectiveActionItemDto> correctiveActions
) {
}