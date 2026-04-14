package tn.enicarthage.auditmanagementback.dto.Vote;

import jakarta.validation.constraints.NotNull;

public record AddVoteDto(

                         @NotNull(message = "Idea Id is required!")
                         Long ideaId) {
}
