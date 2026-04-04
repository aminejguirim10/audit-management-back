package tn.enicarthage.auditmanagementback.dto.Reponse;

import jakarta.validation.constraints.NotNull;

public record UpdateReponseDto(@NotNull(message = "ReponseId est requis !")
                               Long reponseId,

                               @NotNull(message = "Option est requise !")
                               Long optionId) {
}
