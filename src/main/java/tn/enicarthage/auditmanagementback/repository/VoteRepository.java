package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.enicarthage.auditmanagementback.model.Vote;

import java.util.Optional;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    Optional<Vote> findByEtudiantIdAndIdeaId(Long etudiantId, Long ideaId);
}

