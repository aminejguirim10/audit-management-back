package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.enicarthage.auditmanagementback.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
}

