package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.enicarthage.auditmanagementback.model.TypeAudit;


public interface TypeAuditRepository extends JpaRepository<TypeAudit, Long> {
    boolean existsByName(String name);
}

