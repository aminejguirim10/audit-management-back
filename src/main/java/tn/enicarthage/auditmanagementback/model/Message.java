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
    name = "messages",
    indexes = {
        @Index(name = "idx_messages_audit_id_id", columnList = "audit_id, id"),
        @Index(name = "idx_messages_receiver_id", columnList = "receiver_id"),
        @Index(name = "idx_messages_sender_id", columnList = "sender_id")
    }
)
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String content;
    @Column(name = "sent_at", columnDefinition = "TIMESTAMP WITHOUT TIME ZONE")
    private LocalDateTime sentAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="audit_id")
    @org.hibernate.annotations.OnDelete(action = OnDeleteAction.CASCADE)
    private Audit audit;

    @OneToOne(mappedBy = "message", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Notification notification;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id")
    @org.hibernate.annotations.OnDelete(action = OnDeleteAction.CASCADE)
    private User receiver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id")
    @org.hibernate.annotations.OnDelete(action = OnDeleteAction.CASCADE)
    private User sender;
}
