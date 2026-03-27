package tn.enicarthage.auditmanagementback.dto.TypeAudit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AddTypeAuditDto(

        @NotBlank(message = "Name is required!")
        String name,

        @NotBlank(message = "Description is required!")
        String description,

        @NotBlank(message = "Color is required!")
        @Pattern(
                regexp = "^#[0-9A-Fa-f]{6}$",
                message = "Color must be a valid hex code of 7 characters (ex: #FF5733)"
        )
        String color

) {}