package tn.enicarthage.auditmanagementback.dto.AiConversation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PersistAiConversationTurnRequest(
        @NotBlank(message = "Le message utilisateur est requis")
        String userContent,

        @NotBlank(message = "Le message assistant est requis")
        String assistantContent,

        @Size(max = 80, message = "Le critere ne doit pas depasser 80 caracteres")
        String auditCriterion,

        @Valid
        @Size(max = 5, message = "Vous ne pouvez pas envoyer plus de 5 images")
        List<PersistAiConversationImageRequest> images
) {
}
