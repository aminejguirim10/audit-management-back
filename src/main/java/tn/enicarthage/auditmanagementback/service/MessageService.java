package tn.enicarthage.auditmanagementback.service;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.enicarthage.auditmanagementback.dto.Message.MessageResponseDto;
import tn.enicarthage.auditmanagementback.dto.Message.SendMessageRequest;
import tn.enicarthage.auditmanagementback.dto.Notification.NotificationResponseDto;
import tn.enicarthage.auditmanagementback.exception.AuditNotFoundException;
import tn.enicarthage.auditmanagementback.exception.InvalidMessageTargetException;
import tn.enicarthage.auditmanagementback.exception.UnauthorizedAuditAccessException;
import tn.enicarthage.auditmanagementback.model.Audit;
import tn.enicarthage.auditmanagementback.model.Audite;
import tn.enicarthage.auditmanagementback.model.Auditeur;
import tn.enicarthage.auditmanagementback.model.Message;
import tn.enicarthage.auditmanagementback.model.Notification;
import tn.enicarthage.auditmanagementback.model.User;
import tn.enicarthage.auditmanagementback.repository.AuditRepository;
import tn.enicarthage.auditmanagementback.repository.MessageRepository;
import tn.enicarthage.auditmanagementback.repository.NotificationRepository;
import tn.enicarthage.auditmanagementback.repository.UserRepository;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class MessageService {

    private final MessageRepository messageRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;
    private final AuditRepository auditRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public MessageService(
            MessageRepository messageRepository,
            NotificationRepository notificationRepository,
            NotificationService notificationService,
            AuditRepository auditRepository,
            UserRepository userRepository,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.messageRepository = messageRepository;
        this.notificationRepository = notificationRepository;
        this.notificationService = notificationService;
        this.auditRepository = auditRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public MessageResponseDto sendMessage(Long auditId, SendMessageRequest request, String senderEmail) {
        User sender = userRepository.findByEmail(senderEmail)
                .orElseThrow(() -> new UnauthorizedAuditAccessException("Utilisateur connecte introuvable"));

        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new AuditNotFoundException("Audit n'existe pas"));

        audit = ensureParticipantsPresence(audit, sender);
        ensureParticipant(audit, sender.getId());

        User receiver = resolveReceiver(audit, sender, request.receiverId());

        Message message = Message.builder()
                .audit(audit)
                .sender(sender)
                .receiver(receiver)
                .content(request.content().trim())
                .sentAt(LocalDateTime.now())
                .build();

        Message savedMessage = messageRepository.save(message);
        MessageResponseDto messageDto = toMessageResponseDto(savedMessage);

        messagingTemplate.convertAndSend("/topic/chat/audit/" + auditId, messageDto);

        if (notificationService.isUserViewingAudit(receiver.getId(), auditId)) {
            return messageDto;
        }

        Notification notification = Notification.builder()
                .content(buildNotificationContent(savedMessage))
                .createdAt(LocalDateTime.now())
                .isRead(false)
                .receiver(receiver)
                .message(savedMessage)
                .build();

        Notification savedNotification = notificationRepository.save(notification);
        savedMessage.setNotification(savedNotification);

        NotificationResponseDto notificationDto = toNotificationResponseDto(savedNotification);
        messagingTemplate.convertAndSendToUser(receiver.getEmail(), "/queue/notifications", notificationDto);

        long unreadCount = notificationRepository.countByReceiverIdAndIsReadFalse(receiver.getId());
        messagingTemplate.convertAndSendToUser(receiver.getEmail(), "/queue/notifications/unread-count", unreadCount);

        return messageDto;
    }

    @Transactional(readOnly = true)
    public List<MessageResponseDto> getMessagesByAudit(Long auditId, String userEmail, int limit) {
        Long currentUserId = userRepository.findIdByEmail(userEmail)
            .orElseThrow(() -> new UnauthorizedAuditAccessException("Utilisateur connecte introuvable"));

        if (!auditRepository.existsById(auditId)) {
            throw new AuditNotFoundException("Audit n'existe pas");
        }

        boolean allowed = auditRepository.existsConversationParticipant(auditId, currentUserId);
        if (!allowed) {
            allowed = messageRepository.existsConversationParticipantByMessage(auditId, currentUserId);
        }

        if (!allowed) {
            User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UnauthorizedAuditAccessException("Utilisateur connecte introuvable"));

            Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new AuditNotFoundException("Audit n'existe pas"));

            audit = ensureParticipantsPresence(audit, currentUser);
            ensureParticipant(audit, currentUser.getId());
        }

        int safeLimit = Math.min(Math.max(limit, 1), 500);

        return messageRepository.findRecentMessageRows(auditId, safeLimit)
                .stream()
            .map(this::toMessageResponseDto)
                .toList();
    }

    private Audit ensureParticipantsPresence(Audit audit, User sender) {
        boolean updated = false;

        if (audit.getAuditeur() == null && sender instanceof Auditeur auditeurSender) {
            audit.setAuditeur(auditeurSender);
            updated = true;
        }

        if (audit.getAudite() == null && sender instanceof Audite auditeSender) {
            audit.setAudite(auditeSender);
            updated = true;
        }

        if (updated) {
            return auditRepository.save(audit);
        }

        return audit;
    }

    private void ensureParticipant(Audit audit, Long userId) {
        boolean isAudite = audit.getAudite() != null && Objects.equals(audit.getAudite().getId(), userId);
        boolean isAuditeur = audit.getAuditeur() != null && Objects.equals(audit.getAuditeur().getId(), userId);

        if (!isAudite && !isAuditeur) {
            throw new UnauthorizedAuditAccessException("Vous n'avez pas acces a cette conversation d'audit");
        }
    }

    private User resolveReceiver(Audit audit, User sender, Long requestedReceiverId) {
        User audite = audit.getAudite();
        User auditeur = audit.getAuditeur();

        if (audite == null || auditeur == null) {
            throw new InvalidMessageTargetException("Audit invalide: audite ou auditeur manquant");
        }

        if (requestedReceiverId == null) {
            if (Objects.equals(sender.getId(), audite.getId())) {
                return auditeur;
            }
            if (Objects.equals(sender.getId(), auditeur.getId())) {
                return audite;
            }
            throw new UnauthorizedAuditAccessException("Vous n'etes pas participant de cet audit");
        }

        if (!Objects.equals(requestedReceiverId, audite.getId()) && !Objects.equals(requestedReceiverId, auditeur.getId())) {
            throw new InvalidMessageTargetException("Le destinataire doit appartenir a cet audit");
        }

        if (Objects.equals(requestedReceiverId, sender.getId())) {
            throw new InvalidMessageTargetException("Vous ne pouvez pas vous envoyer un message a vous-meme");
        }

        return Objects.equals(requestedReceiverId, audite.getId()) ? audite : auditeur;
    }

    private String buildNotificationContent(Message message) {
        String senderName = message.getSender() != null ? message.getSender().getName() : "Utilisateur";
        String auditTitle = message.getAudit() != null ? message.getAudit().getTitle() : "audit";
        return senderName + " vous a envoye un message dans l'audit " + auditTitle;
    }

    private MessageResponseDto toMessageResponseDto(Message message) {
        return new MessageResponseDto(
                message.getId(),
                message.getAudit() != null ? message.getAudit().getId() : null,
                message.getSender() != null ? message.getSender().getId() : null,
                message.getSender() != null ? message.getSender().getName() : null,
                message.getReceiver() != null ? message.getReceiver().getId() : null,
                message.getReceiver() != null ? message.getReceiver().getName() : null,
                message.getContent(),
                message.getSentAt()
        );
    }

    private MessageResponseDto toMessageResponseDto(Object[] row) {
        Long id = toLong(row[0]);
        Long mappedAuditId = toLong(row[1]);
        Long senderId = toLong(row[2]);
        String senderName = row[3] != null ? row[3].toString() : null;
        Long receiverId = toLong(row[4]);
        String receiverName = row[5] != null ? row[5].toString() : null;
        String content = row[6] != null ? row[6].toString() : "";
        LocalDateTime sentAt = toLocalDateTime(row[7]);

        return new MessageResponseDto(
                id,
                mappedAuditId,
                senderId,
                senderName,
                receiverId,
                receiverName,
                content,
                sentAt
        );
    }

    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }

        if (value instanceof Number number) {
            return number.longValue();
        }

        return Long.valueOf(value.toString());
    }

    private LocalDateTime toLocalDateTime(Object value) {
        if (value == null) {
            return null;
        }

        if (value instanceof LocalDateTime localDateTime) {
            return localDateTime;
        }

        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }

        if (value instanceof LocalDate localDate) {
            return localDate.atStartOfDay();
        }

        return LocalDateTime.parse(value.toString());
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