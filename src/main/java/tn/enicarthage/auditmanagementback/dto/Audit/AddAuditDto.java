package tn.enicarthage.auditmanagementback.dto.Audit;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import tn.enicarthage.auditmanagementback.dto.Question.AddQuestionDto;
import tn.enicarthage.auditmanagementback.model.AuditStatus;
import tn.enicarthage.auditmanagementback.model.Department;

import java.time.LocalDate;
import java.util.List;

public record AddAuditDto(
        @NotBlank(message ="Titre est requis!")
        String title,
        @NotNull(message ="Departement est requis!")
        Department department,
        @NotNull(message ="Date de debut est requise!")
         LocalDate dateDebut,
         @NotNull(message ="Date de de est requise!")
         LocalDate dateFin,
         @NotNull(message = "Type d'audit id est requis!")
         Long typeAuditId,
         @NotNull(message ="Audité est requis!")
         Long auditeId,
         @NotNull(message ="Auditeur est requis!")
         Long auditeurId,
         @NotEmpty(message = "Un audit doit contenir au moins une question !")
         @Valid
         List<AddQuestionDto> questions

) {
}
