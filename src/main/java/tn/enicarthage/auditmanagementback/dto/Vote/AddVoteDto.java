package tn.enicarthage.auditmanagementback.dto.Vote;

import jakarta.validation.constraints.NotNull;

public record AddVoteDto(@NotNull(message = "Student Id is required!")
                         Long studentId,

                         @NotNull(message = "Idea Id is required!")
                         Long ideaId) {
}
