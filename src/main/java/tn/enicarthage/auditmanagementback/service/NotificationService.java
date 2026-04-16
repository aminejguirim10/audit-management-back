package tn.enicarthage.auditmanagementback.service;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;
import tn.enicarthage.auditmanagementback.dto.Notification.NotificationResponseDto;
import tn.enicarthage.auditmanagementback.exception.NotificationNotFoundException;
import tn.enicarthage.auditmanagementback.exception.UnauthorizedAuditAccessException;
import tn.enicarthage.auditmanagementback.model.Message;
import tn.enicarthage.auditmanagementback.model.Notification;
import tn.enicarthage.auditmanagementback.model.User;
import tn.enicarthage.auditmanagementback.repository.NotificationRepository;
import tn.enicarthage.auditmanagementback.repository.UserRepository;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final ConcurrentHashMap<Long, Long> activeAuditByUser = new ConcurrentHashMap<>();

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponseDto> getMyNotifications(String userEmail, int limit) {
        Long userId = findUserIdByEmail(userEmail);
        int safeLimit = Math.min(Math.max(limit, 1), 100);

        return notificationRepository.findRecentNotificationDtosByReceiverId(
                userId,
                PageRequest.of(0, safeLimit)
        );
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String userEmail) {
        Long userId = findUserIdByEmail(userEmail);
        return notificationRepository.countByReceiverIdAndIsReadFalse(userId);
    }

    public NotificationResponseDto markAsRead(Long notificationId, String userEmail) {
        Long userId = findUserIdByEmail(userEmail);

        Notification notification = notificationRepository.findByIdAndReceiverId(notificationId, userId)
                .orElseThrow(() -> new NotificationNotFoundException("Notification introuvable"));

        if (!notification.isRead()) {
            notification.setRead(true);
            notification = notificationRepository.save(notification);
            pushUnreadCount(userId, userEmail);
        }

        return toNotificationResponseDto(notification);
    }

    public long markAuditNotificationsAsRead(Long auditId, String userEmail) {
        Long userId = findUserIdByEmail(userEmail);
        int updatedCount = notificationRepository.markUnreadByReceiverIdAndAuditIdAsRead(userId, auditId);
        pushUnreadCount(userId, userEmail);
        return updatedCount;
    }

    public void setActiveAuditForCurrentUser(Long auditId, String userEmail) {
        Long userId = findUserIdByEmail(userEmail);
        activeAuditByUser.put(userId, auditId);
    }

    public void clearActiveAuditForCurrentUser(Long auditId, String userEmail) {
        Long userId = findUserIdByEmail(userEmail);
        if (auditId == null) {
            activeAuditByUser.remove(userId);
            return;
        }

        activeAuditByUser.computeIfPresent(
                userId,
                (key, value) -> Objects.equals(value, auditId) ? null : value
        );
    }

    @Transactional(readOnly = true)
    public boolean isUserViewingAudit(Long userId, Long auditId) {
        return Objects.equals(activeAuditByUser.get(userId), auditId);
    }

    private Long findUserIdByEmail(String userEmail) {
        return userRepository.findIdByEmail(userEmail)
                .orElseThrow(() -> new UnauthorizedAuditAccessException("Utilisateur connecte introuvable"));
    }

    private void pushUnreadCount(Long userId, String userEmail) {
        long unreadCount = notificationRepository.countByReceiverIdAndIsReadFalse(userId);
        messagingTemplate.convertAndSendToUser(userEmail, "/queue/notifications/unread-count", unreadCount);
    }

    private NotificationResponseDto toNotificationResponseDto(Notification notification) {
        Message message = notification.getMessage();

        return new NotificationResponseDto(
                notification.getId(),
                notification.getContent(),
                notification.getCreatedAt(),
                notification.isRead(),
                message != null ? message.getId() : null,
                message != null && message.getAudit() != null ? message.getAudit().getId() : null,
                message != null && message.getSender() != null ? message.getSender().getId() : null,
                message != null && message.getSender() != null ? message.getSender().getName() : null
        );
    }
}