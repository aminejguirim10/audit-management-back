package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import tn.enicarthage.auditmanagementback.model.Message;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
	@Query(value = """
		select recent.id as msg_id,
		       recent.audit_id as audit_id,
		       recent.sender_id as sender_id,
		       sender_u.name as sender_name,
		       recent.receiver_id as receiver_id,
		       receiver_u.name as receiver_name,
		       recent.content as message_content,
		       to_char(
		           coalesce(
		               case
		                   when recent.sent_at::time = time '00:00:00'
		                        and notif.created_at is not null
		                        and notif.created_at::time <> time '00:00:00'
		                   then notif.created_at
		               end,
		               recent.sent_at
		           ),
		           'YYYY-MM-DD"T"HH24:MI:SS'
		       ) as sent_at
		from (
			select m.id, m.audit_id, m.sender_id, m.receiver_id, m.content, m.sent_at
			from messages m
			where m.audit_id = :auditId
			order by m.id desc
			limit :limit
		) recent
		left join users sender_u on sender_u.id = recent.sender_id
		left join users receiver_u on receiver_u.id = recent.receiver_id
		left join notifications notif on notif.message_id = recent.id
		order by recent.id asc
	""", nativeQuery = true)
	List<Object[]> findRecentMessageRows(@Param("auditId") Long auditId, @Param("limit") int limit);

	@Query(value = """
		select exists(
			select 1
			from messages m
			where m.audit_id = :auditId
			and (m.sender_id = :userId or m.receiver_id = :userId)
		)
	""", nativeQuery = true)
	boolean existsConversationParticipantByMessage(@Param("auditId") Long auditId, @Param("userId") Long userId);
}

