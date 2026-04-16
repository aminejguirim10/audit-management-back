package tn.enicarthage.auditmanagementback.dto.Audit;

import tn.enicarthage.auditmanagementback.model.AuditStatus;
import tn.enicarthage.auditmanagementback.model.Department;

import java.time.LocalDate;

public record ChatAuditSummaryDto(
        Long id,
        String title,
        AuditStatus status,
        Department department,
        LocalDate dateDebut,
        LocalDate dateFin,
        String typeAuditName,
        Long auditeId,
        String auditeName,
        Long auditeurId,
        String auditeurName
) {
}