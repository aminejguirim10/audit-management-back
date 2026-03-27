package tn.enicarthage.auditmanagementback.dto.TypeAudit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AddTypeAuditDto(

        @NotBlank(message = "Le nom est obligatoire !")
        String name,

        @NotBlank(message = "La description est obligatoire !")
        String description,

        @NotBlank(message = "La couleur est obligatoire !")
        @Pattern(
                regexp = "^#[0-9A-Fa-f]{6}$",
                message = "La couleur doit être un code hexadécimal valide de 7 caractères (ex: #FF5733)"
        )
        String color

) {}