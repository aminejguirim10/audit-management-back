package tn.enicarthage.auditmanagementback.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.dto.Message.MessageResponseDto;
import tn.enicarthage.auditmanagementback.dto.Message.SendMessageRequest;
import tn.enicarthage.auditmanagementback.exception.UnauthorizedAuditAccessException;
import tn.enicarthage.auditmanagementback.service.MessageService;

import java.util.List;

@RestController
@RequestMapping("/messages")
@AllArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping("/audits/{auditId}")
    public ResponseEntity<ApiResponse<MessageResponseDto>> sendMessage(
            @PathVariable Long auditId,
            @Valid @RequestBody SendMessageRequest request,
            Authentication authentication
    ) {
        String userEmail = extractCurrentUserEmail(authentication);
        MessageResponseDto savedMessage = messageService.sendMessage(auditId, request, userEmail);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Message envoye avec succes", savedMessage));
    }

    @GetMapping("/audits/{auditId}")
    public ResponseEntity<ApiResponse<List<MessageResponseDto>>> getMessagesByAudit(
            @PathVariable Long auditId,
            @RequestParam(name = "limit", defaultValue = "100") int limit,
            Authentication authentication
    ) {
        String userEmail = extractCurrentUserEmail(authentication);
        List<MessageResponseDto> messages = messageService.getMessagesByAudit(auditId, userEmail, limit);

        return ResponseEntity.ok(new ApiResponse<>("Messages recuperes avec succes", messages));
    }

    private String extractCurrentUserEmail(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication.getName() == null) {
            throw new UnauthorizedAuditAccessException("Utilisateur non authentifie");
        }
        return authentication.getName();
    }
}