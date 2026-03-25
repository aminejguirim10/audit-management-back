package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.enicarthage.auditmanagementback.model.CorrectiveAction;
import tn.enicarthage.auditmanagementback.model.User;

public interface CorrectiveActionRepository extends JpaRepository<CorrectiveAction, Long> {
}

