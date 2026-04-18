package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import tn.enicarthage.auditmanagementback.model.AiConversationMessage;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AiConversationMessageRepository extends JpaRepository<AiConversationMessage, Long> {
    List<AiConversationMessage> findByConversationIdOrderByIdAsc(Long conversationId);

    Optional<AiConversationMessage> findTopByConversationIdOrderByIdDesc(Long conversationId);

    long countByConversationId(Long conversationId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "delete from ai_conversation_messages where conversation_id = :conversationId", nativeQuery = true)
    int deleteByConversationId(@Param("conversationId") Long conversationId);

    @Query(value = """
        select m.id as messageId,
               m.role as role,
               m.content as content,
               m.audit_criterion as auditCriterion,
               m.created_at as messageCreatedAt,
               i.id as imageId,
               i.filename as imageFilename,
               i.media_type as imageMediaType,
               i.bucket_name as imageBucketName,
               i.storage_path as imageStoragePath,
               i.public_url as imagePublicUrl,
               i.created_at as imageCreatedAt
        from ai_conversation_messages m
        left join ai_conversation_images i on i.message_id = m.id
        where m.conversation_id = :conversationId
        order by m.id asc, i.id asc
        """, nativeQuery = true)
    List<AiConversationMessageDetailRow> findDetailRowsByConversationId(
            @Param("conversationId") Long conversationId
    );

    interface AiConversationMessageDetailRow {
        Long getMessageId();

        String getRole();

        String getContent();

        String getAuditCriterion();

        LocalDateTime getMessageCreatedAt();

        Long getImageId();

        String getImageFilename();

        String getImageMediaType();

        String getImageBucketName();

        String getImageStoragePath();

        String getImagePublicUrl();

        LocalDateTime getImageCreatedAt();
    }
}
