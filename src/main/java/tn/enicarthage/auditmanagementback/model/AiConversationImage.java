package tn.enicarthage.auditmanagementback.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(
        name = "ai_conversation_images",
        indexes = {
                @Index(name = "idx_ai_conversation_images_conversation_id", columnList = "conversation_id"),
                @Index(name = "idx_ai_conversation_images_message_id", columnList = "message_id")
        }
)
public class AiConversationImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "filename", length = 255)
    private String filename;

    @Column(name = "media_type", length = 120)
    private String mediaType;

    @Column(name = "bucket_name", length = 120)
    private String bucketName;

    @Column(name = "storage_path", length = 700, nullable = false)
    private String storagePath;

    @Column(name = "public_url", columnDefinition = "TEXT", nullable = false)
    private String publicUrl;

    @Column(name = "created_at", columnDefinition = "TIMESTAMP WITHOUT TIME ZONE", nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    private AiConversation conversation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message_id", nullable = false)
    private AiConversationMessage message;
}
