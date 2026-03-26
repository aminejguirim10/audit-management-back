package tn.enicarthage.auditmanagementback.dto.TypeAudit;

import tn.enicarthage.auditmanagementback.model.Department;

public record FindOneTypeAuditDto(
        Long id,
        String name,
        String description,
        String color,
        Department department
) {}