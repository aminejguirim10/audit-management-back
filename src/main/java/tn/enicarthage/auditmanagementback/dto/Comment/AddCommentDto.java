package tn.enicarthage.auditmanagementback.dto.Comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddCommentDto(
                             @NotBlank(message = "Contenu est requis!")
                             String content,

                             @NotNull(message = "Etudiant est requis!")
                             Long studentId,

                             @NotNull(message = "Idee est requise!")
                             Long ideaId) {
}
