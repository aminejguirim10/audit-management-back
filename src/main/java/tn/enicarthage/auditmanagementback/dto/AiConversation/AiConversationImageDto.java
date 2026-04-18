package tn.enicarthage.auditmanagementback.dto.AiConversation;

import java.time.LocalDateTime;

public record AiConversationImageDto(
        Long id,
        String filename,
        String mediaType,
        String bucketName,
        String storagePath,
        String publicUrl,
        LocalDateTime createdAt
) {
}
