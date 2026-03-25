package tn.enicarthage.auditmanagementback.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "options")
public class Option {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String label;
    private int sortOrder; // 1-2-3-... etc

    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;

    @OneToOne(mappedBy = "optionChoisie")
    private Reponse reponse;

}



