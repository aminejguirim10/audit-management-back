package tn.enicarthage.auditmanagementback.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;
import tn.enicarthage.auditmanagementback.dto.Message.SendMessageRequest;
import tn.enicarthage.auditmanagementback.exception.UnauthorizedAuditAccessException;
import tn.enicarthage.auditmanagementback.service.MessageService;

import java.security.Principal;

@Controller
@AllArgsConstructor
public class ChatSocketController {

    private final MessageService messageService;

    @MessageMapping("/chat/audit/{auditId}")
    public void sendMessage(
            @DestinationVariable Long auditId,
            @Valid @Payload SendMessageRequest request,
            Principal principal
    ) {
        if (principal == null || principal.getName() == null || principal.getName().isBlank()) {
            throw new UnauthorizedAuditAccessException("Utilisateur non authentifie pour WebSocket");
        }

        messageService.sendMessage(auditId, request, principal.getName());
    }
}