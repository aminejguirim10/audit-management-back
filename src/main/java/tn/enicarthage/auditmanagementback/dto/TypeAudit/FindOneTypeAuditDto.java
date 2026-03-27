package tn.enicarthage.auditmanagementback.dto.TypeAudit;

public record FindOneTypeAuditDto(
        Long id,
        String name,
        String description,
        String color
) {}