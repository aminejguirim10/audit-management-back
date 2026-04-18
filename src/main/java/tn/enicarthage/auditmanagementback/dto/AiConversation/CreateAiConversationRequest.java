package tn.enicarthage.auditmanagementback.dto.AiConversation;

import jakarta.validation.constraints.Size;

public record CreateAiConversationRequest(
        @Size(max = 180, message = "Le titre ne doit pas depasser 180 caracteres")
        String title
) {
}
