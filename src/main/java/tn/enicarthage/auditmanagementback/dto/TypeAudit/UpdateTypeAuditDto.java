package tn.enicarthage.auditmanagementback.dto.TypeAudit;

import jakarta.validation.constraints.Pattern;

public record UpdateTypeAuditDto(

        String name,

        String description,

        @Pattern(
                regexp = "^#[0-9A-Fa-f]{6}$",
                message = "Color must be a valid hex code of 7 characters (ex: #FF5733)"
        )
        String color

) {}