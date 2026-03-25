package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.enicarthage.auditmanagementback.model.Audite;


public interface AuditeRepository extends JpaRepository<Audite, Long> {
}
