package tn.enicarthage.auditmanagementback.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(
    name = "notifications",
    indexes = {
        @Index(name = "idx_notifications_receiver_id", columnList = "receiver_id"),
        @Index(name = "idx_notifications_receiver_id_id", columnList = "receiver_id, id"),
        @Index(name = "idx_notifications_receiver_read", columnList = "receiver_id, is_read"),
        @Index(name = "idx_notifications_message_id", columnList = "message_id")
    }
)
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String content;
    @Column(name = "created_at", columnDefinition = "TIMESTAMP WITHOUT TIME ZONE")
    private LocalDateTime createdAt;
    private boolean isRead;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id")
    @org.hibernate.annotations.OnDelete(action = OnDeleteAction.CASCADE)
    private User receiver;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="message_id")
    @org.hibernate.annotations.OnDelete(action = OnDeleteAction.CASCADE)
    private Message message;

}
