package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.enicarthage.auditmanagementback.model.AiConversationImage;

import java.util.List;

public interface AiConversationImageRepository extends JpaRepository<AiConversationImage, Long> {
    List<AiConversationImage> findByConversationIdOrderByIdAsc(Long conversationId);

    long countByConversationId(Long conversationId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "delete from ai_conversation_images where conversation_id = :conversationId", nativeQuery = true)
    int deleteByConversationId(@Param("conversationId") Long conversationId);
}
