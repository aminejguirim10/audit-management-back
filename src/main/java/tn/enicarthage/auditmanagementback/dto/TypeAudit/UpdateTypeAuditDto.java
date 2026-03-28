package tn.enicarthage.auditmanagementback.dto.TypeAudit;

import jakarta.validation.constraints.Pattern;

public record UpdateTypeAuditDto(

        String name,

        String description,

        @Pattern(
                regexp = "^#[0-9A-Fa-f]{6}$",
                message = "La couleur doit être un code hexadécimal valide de 7 caractères (ex: #FF5733)"
        )
        String color

) {}