package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import tn.enicarthage.auditmanagementback.dto.Notification.NotificationResponseDto;
import tn.enicarthage.auditmanagementback.model.Notification;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
	@Query("""
		select new tn.enicarthage.auditmanagementback.dto.Notification.NotificationResponseDto(
			n.id,
			n.content,
			n.createdAt,
			n.isRead,
			m.id,
			m.audit.id,
			sender.id,
			sender.name
		)
		from Notification n
		left join n.message m
		left join m.sender sender
		where n.receiver.id = :receiverId
		order by n.id desc
	""")
	List<NotificationResponseDto> findRecentNotificationDtosByReceiverId(
			@Param("receiverId") Long receiverId,
			Pageable pageable
	);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("""
		update Notification n
		set n.isRead = true
		where n.receiver.id = :receiverId
		and n.isRead = false
		and n.message is not null
		and n.message.audit.id = :auditId
	""")
	int markUnreadByReceiverIdAndAuditIdAsRead(
			@Param("receiverId") Long receiverId,
			@Param("auditId") Long auditId
	);

	long countByReceiverIdAndIsReadFalse(Long receiverId);
	Optional<Notification> findByIdAndReceiverId(Long id, Long receiverId);
}
