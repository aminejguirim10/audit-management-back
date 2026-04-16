package tn.enicarthage.auditmanagementback.dto.Notification;

import java.time.LocalDateTime;

public record NotificationResponseDto(
        Long id,
        String content,
        LocalDateTime createdAt,
        boolean isRead,
        Long messageId,
        Long auditId,
        Long senderId,
        String senderName
) {
}