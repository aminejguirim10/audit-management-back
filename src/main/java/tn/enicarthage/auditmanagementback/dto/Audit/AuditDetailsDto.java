package tn.enicarthage.auditmanagementback.dto.Audit;

import tn.enicarthage.auditmanagementback.dto.Question.FindOneQuestionDto;
import tn.enicarthage.auditmanagementback.model.AuditResult;
import tn.enicarthage.auditmanagementback.model.AuditStatus;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.TypeAudit;

import java.time.LocalDate;
import java.util.List;

public record AuditDetailsDto(String title,
                              Department department,
                              String typeAuditName,
                              AuditStatus status,
                              String auditeName,
                              String auditeurName,
                              LocalDate dateDebut,
                              LocalDate dateFin,
                              int scoreTotal,
                              AuditResult auditResult,
                              List<FindOneQuestionDto> questions) {
}
