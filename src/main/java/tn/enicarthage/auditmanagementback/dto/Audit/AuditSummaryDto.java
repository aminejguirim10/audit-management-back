package tn.enicarthage.auditmanagementback.dto.Audit;

import tn.enicarthage.auditmanagementback.model.AuditStatus;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.TypeAudit;

public record AuditSummaryDto(Long id,
                              String title,
                              AuditStatus status,
                              String typeAuditName,
                              Department department,
                              String auditeName,
                              String auditeurName) {
}
