package tn.enicarthage.auditmanagementback.model;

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
@Table(name = "audites")
public class Audite extends User{

    @OneToMany(mappedBy = "audite", cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true)
    private List<Audit> auditsAssignes;

    @OneToMany(mappedBy = "audite")
    private List<Reponse> reponses;

}
