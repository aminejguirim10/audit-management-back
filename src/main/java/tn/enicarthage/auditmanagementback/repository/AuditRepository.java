package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import tn.enicarthage.auditmanagementback.model.Audit;

import java.util.List;
import java.util.Optional;

public interface AuditRepository extends JpaRepository<Audit, Long> {
  List<Audit> findByAuditeurId(Long auditeurId);
  List<Audit> findByAuditeId(Long auditeId);

	@EntityGraph(attributePaths = {"type", "audite", "auditeur"})
	Optional<Audit> findById(Long id);

	@Query("""
		select distinct a from Audit a
		left join fetch a.type
		left join fetch a.audite
		left join fetch a.auditeur
		where a.audite.id = :auditeId
		order by a.dateDebut desc
	""")
	List<Audit> findByAuditeIdOrderByDateDebutDesc(@Param("auditeId") Long auditeId);

	@Query("""
		select distinct a from Audit a
		left join fetch a.type
		left join fetch a.audite
		left join fetch a.auditeur
		where a.auditeur.id = :auditeurId
		order by a.dateDebut desc
	""")
	List<Audit> findByAuditeurIdOrderByDateDebutDesc(@Param("auditeurId") Long auditeurId);

	@Query(value = """
		select exists(
			select 1
			from audits a
			where a.id = :auditId
			and (a.audite_id = :userId or a.auditeur_id = :userId)
		)
	""", nativeQuery = true)
	boolean existsConversationParticipant(@Param("auditId") Long auditId, @Param("userId") Long userId);
}

