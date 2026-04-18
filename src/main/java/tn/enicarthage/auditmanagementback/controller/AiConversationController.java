package tn.enicarthage.auditmanagementback.controller;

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
public class AiConversationController {

    private final AiConversationService aiConversationService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<AiConversationSummaryDto>>> getMyConversations() {
        List<AiConversationSummaryDto> conversations = aiConversationService.getMyConversations();
        return ResponseEntity.ok(new ApiResponse<>("Conversations IA recuperees avec succes", conversations));
    }

    @PostMapping("/me")
    public ResponseEntity<ApiResponse<AiConversationSummaryDto>> createConversation(
            @Valid @RequestBody(required = false) CreateAiConversationRequest request
    ) {
        AiConversationSummaryDto createdConversation = aiConversationService.createConversation(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Conversation IA creee avec succes", createdConversation));
    }

    @GetMapping("/me/{conversationId}")
    public ResponseEntity<ApiResponse<AiConversationDetailsDto>> getConversationDetails(
            @PathVariable Long conversationId
    ) {
        AiConversationDetailsDto conversation = aiConversationService.getConversationDetails(conversationId);
        return ResponseEntity.ok(new ApiResponse<>("Conversation IA detaillee recuperee avec succes", conversation));
    }

    @PutMapping("/me/{conversationId}")
    public ResponseEntity<ApiResponse<AiConversationSummaryDto>> updateConversationTitle(
            @PathVariable Long conversationId,
            @Valid @RequestBody UpdateAiConversationTitleRequest request
    ) {
        AiConversationSummaryDto updatedConversation = aiConversationService.updateConversationTitle(conversationId, request);
        return ResponseEntity.ok(new ApiResponse<>("Titre de conversation IA mis a jour avec succes", updatedConversation));
    }

    @DeleteMapping("/me/{conversationId}")
    public ResponseEntity<ApiResponse<Void>> deleteConversation(
            @PathVariable Long conversationId
    ) {
        aiConversationService.deleteConversation(conversationId);
        return ResponseEntity.ok(new ApiResponse<>("Conversation IA supprimee avec succes", null));
    }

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
