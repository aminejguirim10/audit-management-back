package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.enicarthage.auditmanagementback.model.Auditeur;

public interface AuditeurRepository extends JpaRepository<Auditeur, Long> {
}

