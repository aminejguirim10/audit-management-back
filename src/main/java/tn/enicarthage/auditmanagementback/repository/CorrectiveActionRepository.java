package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.enicarthage.auditmanagementback.model.CorrectiveAction;

import java.util.List;

public interface CorrectiveActionRepository extends JpaRepository<CorrectiveAction, Long> {
	List<CorrectiveAction> findByAuditIdOrderByIdAsc(Long auditId);
}

