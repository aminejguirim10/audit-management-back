package tn.enicarthage.auditmanagementback.dto.AiConversation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateAiConversationTitleRequest(
        @NotBlank(message = "Le titre de la conversation est requis")
        @Size(max = 180, message = "Le titre ne doit pas depasser 180 caracteres")
        String title
) {
}
