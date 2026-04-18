package tn.enicarthage.auditmanagementback.dto.AiConversation;

import java.time.LocalDateTime;

public record AiConversationSummaryDto(
        Long id,
        String title,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime lastMessageAt,
        String lastMessagePreview,
        Long messageCount,
        Long imageCount
) {
}
