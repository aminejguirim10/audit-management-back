package tn.enicarthage.auditmanagementback.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(
    name = "audits",
    indexes = {
        @Index(name = "idx_audits_audite_id", columnList = "audite_id"),
        @Index(name = "idx_audits_auditeur_id", columnList = "auditeur_id")
    }
)
public class Audit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    @Enumerated(EnumType.STRING)
    private  AuditStatus status;

    @Enumerated(EnumType.STRING)
    private Department department;
    private LocalDate dateDebut;
    private LocalDate dateFin;

    private int scoreTotal;
    @Enumerated(EnumType.STRING)
    private AuditResult result;

    @ManyToOne
    @JoinColumn(name = "typeAudit_id")
    private TypeAudit type;

    @OneToMany(mappedBy="audit", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CorrectiveAction> correctiveActions;

    @OneToMany(mappedBy="audit",cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Question> questions;

    @OneToMany(mappedBy = "audit",cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Message> messages;

    @ManyToOne
    @JoinColumn(name="audite_id")
    private Audite audite;

    @ManyToOne
    @JoinColumn(name="auditeur_id")
    private Auditeur auditeur;
}
