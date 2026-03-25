package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.enicarthage.auditmanagementback.model.Audit;

public interface AuditRepository extends JpaRepository<Audit, Long> {
}

