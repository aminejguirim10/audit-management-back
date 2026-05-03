package tn.enicarthage.auditmanagementback.dto.Audit;

import tn.enicarthage.auditmanagementback.model.AuditStatus;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.TypeAudit;

import java.time.LocalDate;

public record AuditSummaryDto(Long id,
                              String title,
                              AuditStatus status,
                              String typeAuditName,
                              Department department,
                              String auditeName,
                              String auditeurName,
                              LocalDate dateDebut,
                              LocalDate dateFin,
                              Integer scoreTotal,
                              Integer nombreQuestions) {
}
