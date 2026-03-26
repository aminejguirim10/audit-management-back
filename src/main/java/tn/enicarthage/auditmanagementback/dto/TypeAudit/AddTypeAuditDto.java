package tn.enicarthage.auditmanagementback.dto.TypeAudit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.enicarthage.auditmanagementback.model.Department;

public record AddTypeAuditDto(
        @NotBlank(message = "Name is required!")
        String name,

        @NotBlank(message = "Description is required!")
        String description,

        @NotBlank(message = "Color is required!")
        String color,

        @NotNull(message = "Department is required!")
        Department department
) {}