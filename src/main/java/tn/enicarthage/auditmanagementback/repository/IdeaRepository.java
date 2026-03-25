package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.enicarthage.auditmanagementback.model.Idea;

public interface IdeaRepository extends JpaRepository<Idea, Long> {
}

