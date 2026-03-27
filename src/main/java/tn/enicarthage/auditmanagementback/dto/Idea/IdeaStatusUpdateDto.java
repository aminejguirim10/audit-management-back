package tn.enicarthage.auditmanagementback.dto.Idea;


import jakarta.validation.constraints.NotNull;
import tn.enicarthage.auditmanagementback.model.IdeaStatus;

public record IdeaStatusUpdateDto(
        @NotNull(message = "Idee est requise!")
        Long ideaId,
        @NotNull(message = "Status est requis!")
        IdeaStatus status
) {
}
