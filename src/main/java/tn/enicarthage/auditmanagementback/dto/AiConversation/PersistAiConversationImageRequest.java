package tn.enicarthage.auditmanagementback.dto.AiConversation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PersistAiConversationImageRequest(
        @Size(max = 255, message = "Le nom du fichier ne doit pas depasser 255 caracteres")
        String filename,

        @Size(max = 120, message = "Le media type ne doit pas depasser 120 caracteres")
        String mediaType,

        @Size(max = 120, message = "Le nom du bucket ne doit pas depasser 120 caracteres")
        String bucketName,

        @NotBlank(message = "Le chemin de stockage est requis")
        @Size(max = 700, message = "Le chemin de stockage ne doit pas depasser 700 caracteres")
        String storagePath,

        @NotBlank(message = "L'URL publique est requise")
        @Size(max = 4000, message = "L'URL publique est trop longue")
        String publicUrl
) {
}
