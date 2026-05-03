package tn.enicarthage.auditmanagementback.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "reponses",uniqueConstraints = {
        @UniqueConstraint(columnNames = {"audite_id", "question_id"})
})
public class Reponse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int score; // 0 or 1

    @ManyToOne
    @JoinColumn(name="audite_id")
    private Audite audite;

    @OneToOne
    @JoinColumn(name="question_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Question question;

    @OneToOne
    @JoinColumn(name="option_id")
    private Option optionChoisie;
}
