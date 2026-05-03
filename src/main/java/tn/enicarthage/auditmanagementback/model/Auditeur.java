package tn.enicarthage.auditmanagementback.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@Table(name = "auditeurs")
public class Auditeur extends User {
    @OneToMany(mappedBy = "auditeur", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Audit> auditsCrees;

}
