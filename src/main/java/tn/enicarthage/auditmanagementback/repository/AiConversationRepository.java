package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import tn.enicarthage.auditmanagementback.model.AiConversation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AiConversationRepository extends JpaRepository<AiConversation, Long> {
    List<AiConversation> findByAuditeIdOrderByUpdatedAtDesc(Long auditeId);

    Optional<AiConversation> findByIdAndAuditeId(Long id, Long auditeId);

    boolean existsByIdAndAuditeId(Long id, Long auditeId);

    long countByAuditeId(Long auditeId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
        update ai_conversations
        set title = :title,
            updated_at = :updatedAt
        where id = :conversationId
          and audite_id = :auditeId
        """, nativeQuery = true)
    int updateOwnedConversationTitle(
            @Param("conversationId") Long conversationId,
            @Param("auditeId") Long auditeId,
            @Param("title") String title,
            @Param("updatedAt") LocalDateTime updatedAt
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
        delete from ai_conversations
        where id = :conversationId
          and audite_id = :auditeId
        """, nativeQuery = true)
    int deleteOwnedConversation(
            @Param("conversationId") Long conversationId,
            @Param("auditeId") Long auditeId
    );

    @Query(value = """
        select c.id as id,
               c.title as title,
               c.created_at as createdAt,
               c.updated_at as updatedAt,
               lm.created_at as lastMessageAt,
               lm.content as lastMessagePreview,
               coalesce((select count(*) from ai_conversation_messages m where m.conversation_id = c.id), 0) as messageCount,
               coalesce((select count(*) from ai_conversation_images i where i.conversation_id = c.id), 0) as imageCount
        from ai_conversations c
        left join lateral (
            select m.created_at, m.content
            from ai_conversation_messages m
            where m.conversation_id = c.id
            order by m.id desc
            limit 1
        ) lm on true
        where c.audite_id = :auditeId
        order by c.updated_at desc
        """, nativeQuery = true)
    List<AiConversationSummaryRow> findSummaryRowsByAuditeId(@Param("auditeId") Long auditeId);

    @Query(value = """
        select c.id as id,
               c.title as title,
               c.created_at as createdAt,
               c.updated_at as updatedAt,
               lm.created_at as lastMessageAt,
               lm.content as lastMessagePreview,
               coalesce((select count(*) from ai_conversation_messages m where m.conversation_id = c.id), 0) as messageCount,
               coalesce((select count(*) from ai_conversation_images i where i.conversation_id = c.id), 0) as imageCount
        from ai_conversations c
        left join lateral (
            select m.created_at, m.content
            from ai_conversation_messages m
            where m.conversation_id = c.id
            order by m.id desc
            limit 1
        ) lm on true
        where c.id = :conversationId
          and c.audite_id = :auditeId
        limit 1
        """, nativeQuery = true)
    Optional<AiConversationSummaryRow> findSummaryRowByConversationIdAndAuditeId(
            @Param("conversationId") Long conversationId,
            @Param("auditeId") Long auditeId
    );

    interface AiConversationSummaryRow {
        Long getId();

        String getTitle();

        LocalDateTime getCreatedAt();

        LocalDateTime getUpdatedAt();

        LocalDateTime getLastMessageAt();

        String getLastMessagePreview();

        Long getMessageCount();

        Long getImageCount();
    }
}
