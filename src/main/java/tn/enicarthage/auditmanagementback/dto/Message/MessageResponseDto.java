package tn.enicarthage.auditmanagementback.dto.Message;

import java.time.LocalDateTime;

public record MessageResponseDto(
        Long id,
        Long auditId,
        Long senderId,
        String senderName,
        Long receiverId,
        String receiverName,
        String content,
        LocalDateTime sentAt
) {
}