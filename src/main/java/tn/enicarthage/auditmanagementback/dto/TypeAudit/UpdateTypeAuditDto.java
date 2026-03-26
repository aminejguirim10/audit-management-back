package tn.enicarthage.auditmanagementback.dto.TypeAudit;

import tn.enicarthage.auditmanagementback.model.Department;

public record UpdateTypeAuditDto(
        String name,
        String description,
        String color,
        Department department
) {}