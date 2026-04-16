package tn.enicarthage.auditmanagementback.dto.Message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(
        @NotBlank(message = "Le contenu du message est requis")
        @Size(max = 2000, message = "Le contenu du message ne doit pas depasser 2000 caracteres")
        String content,
        Long receiverId
) {
}