package tn.enicarthage.auditmanagementback.dto.Audit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.enicarthage.auditmanagementback.model.Department;

import java.time.LocalDate;

public record UpdateAuditDto(@NotNull
                             Long auditId,
                             @NotBlank
                             String title,
                             @NotNull
                             Long typeAuditId,
                             @NotNull
                             Department department,
                             @NotNull
                             LocalDate dateDebut,
                             @NotNull
                             LocalDate dateFin) {
}
