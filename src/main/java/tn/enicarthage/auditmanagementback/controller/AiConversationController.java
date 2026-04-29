package tn.enicarthage.auditmanagementback.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.enicarthage.auditmanagementback.dto.AiConversation.AiConversationDetailsDto;
import tn.enicarthage.auditmanagementback.dto.AiConversation.AiConversationSummaryDto;
import tn.enicarthage.auditmanagementback.dto.AiConversation.CreateAiConversationRequest;
import tn.enicarthage.auditmanagementback.dto.AiConversation.PersistAiConversationTurnRequest;
import tn.enicarthage.auditmanagementback.dto.AiConversation.UpdateAiConversationTitleRequest;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.service.AiConversationService;

import java.util.List;

@RestController
@RequestMapping("/ai-conversations")
@AllArgsConstructor
@Tag(name = "Conversations IA", description = "Endpoints pour gérer les conversations IA de l'audité connecté")
public class AiConversationController {

    private final AiConversationService aiConversationService;

    @Operation(summary = "Lister mes conversations IA", description = "Retourne les conversations IA appartenant à l'audité connecté avec leurs aperçus et compteurs.")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<AiConversationSummaryDto>>> getMyConversations() {
        List<AiConversationSummaryDto> conversations = aiConversationService.getMyConversations();
        return ResponseEntity.ok(new ApiResponse<>("Conversations IA recuperees avec succes", conversations));
    }

    @Operation(summary = "Créer une conversation IA", description = "Crée une nouvelle conversation pour l'audité connecté.")
    @PostMapping("/me")
    public ResponseEntity<ApiResponse<AiConversationSummaryDto>> createConversation(
            @Valid @RequestBody(required = false) CreateAiConversationRequest request
    ) {
        AiConversationSummaryDto createdConversation = aiConversationService.createConversation(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Conversation IA creee avec succes", createdConversation));
    }

    @Operation(summary = "Consulter le détail d'une conversation IA", description = "Retourne le détail complet d'une conversation IA appartenant à l'audité connecté, avec ses messages et images.")
    @GetMapping("/me/{conversationId}")
    public ResponseEntity<ApiResponse<AiConversationDetailsDto>> getConversationDetails(
            @PathVariable Long conversationId
    ) {
        AiConversationDetailsDto conversation = aiConversationService.getConversationDetails(conversationId);
        return ResponseEntity.ok(new ApiResponse<>("Conversation IA detaillee recuperee avec succes", conversation));
    }

    @Operation(summary = "Renommer une conversation IA", description = "Met à jour le titre d'une conversation appartenant à l'audité connecté.")
    @PutMapping("/me/{conversationId}")
    public ResponseEntity<ApiResponse<AiConversationSummaryDto>> updateConversationTitle(
            @PathVariable Long conversationId,
            @Valid @RequestBody UpdateAiConversationTitleRequest request
    ) {
        AiConversationSummaryDto updatedConversation = aiConversationService.updateConversationTitle(conversationId, request);
        return ResponseEntity.ok(new ApiResponse<>("Titre de conversation IA mis a jour avec succes", updatedConversation));
    }

    @Operation(summary = "Supprimer une conversation IA", description = "Supprime une conversation IA de l'audité connecté ainsi que ses messages et images associés.")
    @DeleteMapping("/me/{conversationId}")
    public ResponseEntity<ApiResponse<Void>> deleteConversation(
            @PathVariable Long conversationId
    ) {
        aiConversationService.deleteConversation(conversationId);
        return ResponseEntity.ok(new ApiResponse<>("Conversation IA supprimee avec succes", null));
    }

    @Operation(summary = "Enregistrer un échange IA", description = "Ajoute un tour complet à la conversation avec le message utilisateur, la réponse assistant et les images jointes éventuelles, dans la limite autorisée.")
    @PostMapping("/me/{conversationId}/turns")
    public ResponseEntity<ApiResponse<AiConversationSummaryDto>> saveConversationTurn(
            @PathVariable Long conversationId,
            @Valid @RequestBody PersistAiConversationTurnRequest request
    ) {
        AiConversationSummaryDto updatedConversation = aiConversationService.saveTurn(conversationId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Tour IA enregistre avec succes", updatedConversation));
    }
}
