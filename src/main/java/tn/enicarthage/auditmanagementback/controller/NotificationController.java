package tn.enicarthage.auditmanagementback.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.dto.Notification.NotificationResponseDto;
import tn.enicarthage.auditmanagementback.exception.UnauthorizedAuditAccessException;
import tn.enicarthage.auditmanagementback.service.NotificationService;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@AllArgsConstructor
@Tag(name = "Notifications", description = "Endpoints pour consulter et piloter les notifications de l'utilisateur connecté")
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "Lister mes notifications", description = "Retourne les notifications récentes de l'utilisateur connecté, avec une limite configurable.")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<NotificationResponseDto>>> getMyNotifications(
            Authentication authentication,
            @RequestParam(name = "limit", defaultValue = "50") int limit
    ) {
        String userEmail = extractCurrentUserEmail(authentication);
        List<NotificationResponseDto> notifications = notificationService.getMyNotifications(userEmail, limit);

        return ResponseEntity.ok(new ApiResponse<>("Notifications recuperees avec succes", notifications));
    }

    @Operation(summary = "Compter les notifications non lues", description = "Retourne le nombre de notifications non lues pour l'utilisateur connecté.")
    @GetMapping("/me/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(Authentication authentication) {
        String userEmail = extractCurrentUserEmail(authentication);
        long unreadCount = notificationService.getUnreadCount(userEmail);

        return ResponseEntity.ok(new ApiResponse<>("Compteur non lu recupere avec succes", unreadCount));
    }

    @Operation(summary = "Marquer une notification comme lue", description = "Marque une notification comme lue si elle appartient à l'utilisateur connecté.")
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationResponseDto>> markAsRead(
            @PathVariable Long notificationId,
            Authentication authentication
    ) {
        String userEmail = extractCurrentUserEmail(authentication);
        NotificationResponseDto notification = notificationService.markAsRead(notificationId, userEmail);

        return ResponseEntity.ok(new ApiResponse<>("Notification marquee comme lue", notification));
    }

    @Operation(summary = "Marquer les notifications d'un audit comme lues", description = "Porte à l'état lu toutes les notifications liées à un audit donné pour l'utilisateur connecté.")
    @PatchMapping("/me/audits/{auditId}/read")
    public ResponseEntity<ApiResponse<Long>> markAuditNotificationsAsRead(
            @PathVariable Long auditId,
            Authentication authentication
    ) {
        String userEmail = extractCurrentUserEmail(authentication);
        long updatedCount = notificationService.markAuditNotificationsAsRead(auditId, userEmail);
        return ResponseEntity.ok(
                new ApiResponse<>("Notifications d'audit marquees comme lues", updatedCount)
        );
    }

        @Operation(summary = "Définir l'audit actif", description = "Enregistre l'audit actuellement consulté par l'utilisateur afin d'affiner le comportement des notifications temps réel.")
    @PatchMapping("/me/active-audit/{auditId}")
    public ResponseEntity<ApiResponse<Void>> setActiveAudit(
            @PathVariable Long auditId,
            Authentication authentication
    ) {
        String userEmail = extractCurrentUserEmail(authentication);
        notificationService.setActiveAuditForCurrentUser(auditId, userEmail);
        return ResponseEntity.ok(new ApiResponse<>("Contexte audit actif enregistre", null));
    }

    @Operation(summary = "Supprimer l'audit actif", description = "Retire l'audit actif courant de l'utilisateur ou seulement s'il correspond à l'identifiant fourni.")
    @DeleteMapping("/me/active-audit/{auditId}")
    public ResponseEntity<ApiResponse<Void>> clearActiveAudit(
            @PathVariable Long auditId,
            Authentication authentication
    ) {
        String userEmail = extractCurrentUserEmail(authentication);
        notificationService.clearActiveAuditForCurrentUser(auditId, userEmail);
        return ResponseEntity.ok(new ApiResponse<>("Contexte audit actif supprime", null));
    }


    private String extractCurrentUserEmail(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication.getName() == null) {
            throw new UnauthorizedAuditAccessException("Utilisateur non authentifie");
        }
        return authentication.getName();
    }
}