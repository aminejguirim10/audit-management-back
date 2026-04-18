package tn.enicarthage.auditmanagementback.dto.AiConversation;

import java.time.LocalDateTime;
import java.util.List;

public record AiConversationDetailsDto(
        Long id,
        String title,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long messageCount,
        Long imageCount,
        List<AiConversationMessageDto> messages
) {
}
