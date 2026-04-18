package tn.enicarthage.auditmanagementback.dto.AiConversation;

import java.time.LocalDateTime;
import java.util.List;

public record AiConversationMessageDto(
        Long id,
        String role,
        String content,
        String auditCriterion,
        LocalDateTime createdAt,
        List<AiConversationImageDto> images
) {
}
