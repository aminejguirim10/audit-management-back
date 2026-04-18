package tn.enicarthage.auditmanagementback.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.enicarthage.auditmanagementback.dto.AiConversation.AiConversationDetailsDto;
import tn.enicarthage.auditmanagementback.dto.AiConversation.AiConversationImageDto;
import tn.enicarthage.auditmanagementback.dto.AiConversation.AiConversationMessageDto;
import tn.enicarthage.auditmanagementback.dto.AiConversation.AiConversationSummaryDto;
import tn.enicarthage.auditmanagementback.dto.AiConversation.CreateAiConversationRequest;
import tn.enicarthage.auditmanagementback.dto.AiConversation.PersistAiConversationImageRequest;
import tn.enicarthage.auditmanagementback.dto.AiConversation.PersistAiConversationTurnRequest;
import tn.enicarthage.auditmanagementback.dto.AiConversation.UpdateAiConversationTitleRequest;
import tn.enicarthage.auditmanagementback.model.AiConversation;
import tn.enicarthage.auditmanagementback.model.AiConversationImage;
import tn.enicarthage.auditmanagementback.model.AiConversationMessage;
import tn.enicarthage.auditmanagementback.model.AiConversationMessageRole;
import tn.enicarthage.auditmanagementback.model.Role;
import tn.enicarthage.auditmanagementback.model.User;
import tn.enicarthage.auditmanagementback.repository.AiConversationImageRepository;
import tn.enicarthage.auditmanagementback.repository.AiConversationMessageRepository;
import tn.enicarthage.auditmanagementback.repository.AiConversationRepository;
import tn.enicarthage.auditmanagementback.security.util.SecurityUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class AiConversationService {

    private static final int MAX_IMAGES_PER_CONVERSATION = 5;

    private final AiConversationRepository aiConversationRepository;
    private final AiConversationMessageRepository aiConversationMessageRepository;
    private final AiConversationImageRepository aiConversationImageRepository;

    public AiConversationService(
            AiConversationRepository aiConversationRepository,
            AiConversationMessageRepository aiConversationMessageRepository,
            AiConversationImageRepository aiConversationImageRepository
    ) {
        this.aiConversationRepository = aiConversationRepository;
        this.aiConversationMessageRepository = aiConversationMessageRepository;
        this.aiConversationImageRepository = aiConversationImageRepository;
    }

    @Transactional(readOnly = true)
    public List<AiConversationSummaryDto> getMyConversations() {
        User currentAudite = getCurrentAuditeOrThrow();

        return aiConversationRepository.findSummaryRowsByAuditeId(currentAudite.getId())
                .stream()
                .map(this::mapSummaryRow)
                .toList();
    }

    public AiConversationSummaryDto createConversation(CreateAiConversationRequest request) {
        User currentAudite = getCurrentAuditeOrThrow();
        LocalDateTime now = LocalDateTime.now();

        String title = normalizeConversationTitle(request != null ? request.title() : null, currentAudite.getId());

        AiConversation conversation = AiConversation.builder()
                .title(title)
                .createdAt(now)
                .updatedAt(now)
                .audite(currentAudite)
                .build();

        AiConversation saved = aiConversationRepository.save(conversation);

        return new AiConversationSummaryDto(
                saved.getId(),
                saved.getTitle(),
                saved.getCreatedAt(),
                saved.getUpdatedAt(),
                null,
                null,
                0L,
                0L
        );
    }

    public AiConversationSummaryDto updateConversationTitle(
            Long conversationId,
            UpdateAiConversationTitleRequest request
    ) {
        User currentAudite = getCurrentAuditeOrThrow();
        Long auditeId = currentAudite.getId();

        String normalizedTitle = normalizeContent(
                request != null ? request.title() : null,
                "Le titre de la conversation est requis"
        );
        LocalDateTime now = LocalDateTime.now();

        int updatedRows = aiConversationRepository.updateOwnedConversationTitle(
                conversationId,
                auditeId,
                normalizedTitle,
                now
        );
        if (updatedRows == 0) {
            throw new AccessDeniedException("Vous n'avez pas acces a cette conversation IA");
        }

        return aiConversationRepository
                .findSummaryRowByConversationIdAndAuditeId(conversationId, auditeId)
                .map(this::mapSummaryRow)
                .orElseGet(() -> {
                    AiConversation fallbackConversation = AiConversation.builder()
                            .id(conversationId)
                            .title(normalizedTitle)
                            .createdAt(now)
                            .updatedAt(now)
                            .build();
                    return toSummaryFromConversation(fallbackConversation);
                });
    }

    public void deleteConversation(Long conversationId) {
        User currentAudite = getCurrentAuditeOrThrow();
        Long auditeId = currentAudite.getId();

        boolean exists = aiConversationRepository.existsByIdAndAuditeId(conversationId, auditeId);
        if (!exists) {
            throw new AccessDeniedException("Vous n'avez pas acces a cette conversation IA");
        }

        aiConversationImageRepository.deleteByConversationId(conversationId);
        aiConversationMessageRepository.deleteByConversationId(conversationId);

        int deletedRows = aiConversationRepository.deleteOwnedConversation(conversationId, auditeId);
        if (deletedRows == 0) {
            throw new AccessDeniedException("Vous n'avez pas acces a cette conversation IA");
        }
    }

    @Transactional(readOnly = true)
    public AiConversationDetailsDto getConversationDetails(Long conversationId) {
        User currentAudite = getCurrentAuditeOrThrow();

            AiConversation conversation = getOwnedConversationOrThrow(conversationId, currentAudite.getId());

        List<AiConversationMessageRepository.AiConversationMessageDetailRow> rows =
            aiConversationMessageRepository.findDetailRowsByConversationId(conversationId);

        Map<Long, MutableMessageDto> messageMap = new LinkedHashMap<>();

        for (AiConversationMessageRepository.AiConversationMessageDetailRow row : rows) {
            Long messageId = row.getMessageId();
            if (messageId == null) {
                continue;
            }

            MutableMessageDto messageDto = messageMap.computeIfAbsent(
                    messageId,
                    ignored -> new MutableMessageDto(
                            messageId,
                            row.getRole(),
                            row.getContent(),
                            row.getAuditCriterion(),
                            row.getMessageCreatedAt()
                    )
            );

            if (row.getImageId() != null) {
                messageDto.images().add(new AiConversationImageDto(
                        row.getImageId(),
                        row.getImageFilename(),
                        row.getImageMediaType(),
                        row.getImageBucketName(),
                        row.getImageStoragePath(),
                        row.getImagePublicUrl(),
                        row.getImageCreatedAt()
                ));
            }
        }

        List<AiConversationMessageDto> messageDtos = messageMap
                .values()
                .stream()
                .map(item -> new AiConversationMessageDto(
                        item.id(),
                        item.role(),
                        item.content(),
                        item.auditCriterion(),
                        item.createdAt(),
                        List.copyOf(item.images())
                ))
                .toList();

        long imageCount = messageMap.values().stream()
                .mapToLong(item -> item.images().size())
                .sum();

        return new AiConversationDetailsDto(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt(),
                (long) messageDtos.size(),
                imageCount,
                messageDtos
        );
    }

    public AiConversationSummaryDto saveTurn(Long conversationId, PersistAiConversationTurnRequest request) {
        User currentAudite = getCurrentAuditeOrThrow();

        AiConversation conversation = getOwnedConversationOrThrow(conversationId, currentAudite.getId());

        String userContent = normalizeContent(request.userContent(), "Le message utilisateur est requis");
        String assistantContent = normalizeContent(request.assistantContent(), "Le message assistant est requis");
        String auditCriterion = normalizeNullableText(request.auditCriterion());

        List<PersistAiConversationImageRequest> imageRequests =
                request.images() == null ? List.of() : request.images();

        long existingImageCount = aiConversationImageRepository.countByConversationId(conversationId);
        long resultingImageCount = existingImageCount + imageRequests.size();
        if (resultingImageCount > MAX_IMAGES_PER_CONVERSATION) {
            throw new IllegalArgumentException("La conversation ne peut pas depasser 5 images au total");
        }

        LocalDateTime now = LocalDateTime.now();

        AiConversationMessage userMessage = aiConversationMessageRepository.save(
                AiConversationMessage.builder()
                        .conversation(conversation)
                        .role(AiConversationMessageRole.USER)
                        .content(userContent)
                        .auditCriterion(auditCriterion)
                        .createdAt(now)
                        .build()
        );

        if (!imageRequests.isEmpty()) {
            List<AiConversationImage> images = imageRequests.stream()
                    .map(imageRequest -> AiConversationImage.builder()
                            .conversation(conversation)
                            .message(userMessage)
                            .filename(normalizeNullableText(imageRequest.filename()))
                            .mediaType(normalizeNullableText(imageRequest.mediaType()))
                            .bucketName(normalizeNullableText(imageRequest.bucketName()))
                            .storagePath(normalizeContent(imageRequest.storagePath(), "Le chemin de stockage est requis"))
                            .publicUrl(normalizeContent(imageRequest.publicUrl(), "L'URL publique est requise"))
                            .createdAt(now)
                            .build())
                    .toList();

            aiConversationImageRepository.saveAll(images);
        }

        LocalDateTime assistantTimestamp = LocalDateTime.now();

        AiConversationMessage assistantMessage = aiConversationMessageRepository.save(
                AiConversationMessage.builder()
                        .conversation(conversation)
                        .role(AiConversationMessageRole.ASSISTANT)
                        .content(assistantContent)
                        .auditCriterion(auditCriterion)
                        .createdAt(assistantTimestamp)
                        .build()
        );

        conversation.setUpdatedAt(assistantTimestamp);
        aiConversationRepository.save(conversation);

        long messageCount = aiConversationMessageRepository.countByConversationId(conversationId);

        return new AiConversationSummaryDto(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt(),
                assistantMessage.getCreatedAt(),
                truncatePreview(assistantMessage.getContent()),
                messageCount,
                resultingImageCount
        );
    }

    private User getCurrentAuditeOrThrow() {
        if (!SecurityUtils.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifie");
        }

        User currentUser = SecurityUtils.getCurrentUser();
        if (currentUser == null) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifie");
        }

        if (currentUser.getRole() != Role.AUDITE) {
            throw new AccessDeniedException("Seul l'audite peut acceder aux conversations IA");
        }

        return currentUser;
    }

    private AiConversationSummaryDto mapSummaryRow(AiConversationRepository.AiConversationSummaryRow row) {
        return new AiConversationSummaryDto(
                row.getId(),
                row.getTitle(),
                row.getCreatedAt(),
                row.getUpdatedAt(),
                row.getLastMessageAt(),
                truncatePreview(row.getLastMessagePreview()),
                row.getMessageCount() != null ? row.getMessageCount() : 0L,
                row.getImageCount() != null ? row.getImageCount() : 0L
        );
    }

    private AiConversationSummaryDto toSummaryFromConversation(AiConversation conversation) {
        Long conversationId = conversation.getId();
        long messageCount = aiConversationMessageRepository.countByConversationId(conversationId);
        long imageCount = aiConversationImageRepository.countByConversationId(conversationId);

        Optional<AiConversationMessage> lastMessage =
                aiConversationMessageRepository.findTopByConversationIdOrderByIdDesc(conversationId);

        return new AiConversationSummaryDto(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt(),
                lastMessage.map(AiConversationMessage::getCreatedAt).orElse(null),
                lastMessage.map(AiConversationMessage::getContent).map(this::truncatePreview).orElse(null),
                messageCount,
                imageCount
        );
    }

    private AiConversation getOwnedConversationOrThrow(Long conversationId, Long auditeId) {
        return aiConversationRepository
                .findByIdAndAuditeId(conversationId, auditeId)
                .orElseThrow(() -> new AccessDeniedException("Vous n'avez pas acces a cette conversation IA"));
    }

    private String normalizeConversationTitle(String rawTitle, Long auditeId) {
        String normalized = normalizeNullableText(rawTitle);
        if (normalized != null) {
            return normalized;
        }

        long nextIndex = aiConversationRepository.countByAuditeId(auditeId) + 1;
        return "Conversation IA #" + nextIndex;
    }

    private String normalizeContent(String value, String requiredMessage) {
        String normalized = normalizeNullableText(value);
        if (normalized == null) {
            throw new IllegalArgumentException(requiredMessage);
        }
        return normalized;
    }

    private String normalizeNullableText(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String truncatePreview(String content) {
        if (content == null) {
            return null;
        }

        String normalized = content.trim().replaceAll("\\s+", " ");
        if (normalized.length() <= 160) {
            return normalized;
        }

        return normalized.substring(0, 157) + "...";
    }

    private record MutableMessageDto(
            Long id,
            String role,
            String content,
            String auditCriterion,
            LocalDateTime createdAt,
            List<AiConversationImageDto> images
    ) {
        private MutableMessageDto(
                Long id,
                String role,
                String content,
                String auditCriterion,
                LocalDateTime createdAt
        ) {
            this(id, role, content, auditCriterion, createdAt, new ArrayList<>());
        }
    }
}
