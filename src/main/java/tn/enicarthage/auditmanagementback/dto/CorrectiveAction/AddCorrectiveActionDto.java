package tn.enicarthage.auditmanagementback.dto.CorrectiveAction;

import jakarta.validation.constraints.NotBlank;

public record AddCorrectiveActionDto(
        @NotBlank(message = "title est requis!")
        String title,
        @NotBlank(message = "description est requise!")
        String description,
        @NotBlank(message = "priority est requise!")
        String priority,
        @NotBlank(message = "tempsEstime est requis!")
        String tempsEstime
) {
}
