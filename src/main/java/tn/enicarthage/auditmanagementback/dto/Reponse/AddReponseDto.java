package tn.enicarthage.auditmanagementback.dto.Reponse;

import jakarta.validation.constraints.NotNull;

public record AddReponseDto(
        @NotNull(message = "Question est requise !")
        Long questionId,
        @NotNull(message = "Option est requise !")
        Long optionId,
        @NotNull(message = "AuditeId est requis !")
        Long auditeId
) {
}
