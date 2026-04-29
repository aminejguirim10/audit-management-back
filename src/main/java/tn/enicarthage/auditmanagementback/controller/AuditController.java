package tn.enicarthage.auditmanagementback.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.dto.Audit.AddAuditDto;
import tn.enicarthage.auditmanagementback.dto.Audit.AuditDetailsDto;
import tn.enicarthage.auditmanagementback.dto.Audit.AuditSummaryDto;
import tn.enicarthage.auditmanagementback.dto.Audit.ChatAuditSummaryDto;
import tn.enicarthage.auditmanagementback.dto.Audit.UpdateAuditDto;
import tn.enicarthage.auditmanagementback.service.AuditService;

import java.util.List;

@RestController
@RequestMapping("/audits")
@AllArgsConstructor
@Tag(name = "Audits", description = "Endpoints pour la gestion des audits")
public class AuditController {
    private final AuditService auditService;

    @Operation(summary = "Créer un nouvel audit", description = "Permet à un auditeur de créer un nouvel audit.")
    @PostMapping
    @PreAuthorize("hasRole('AUDITEUR')")
    public ResponseEntity<ApiResponse<Object>> addAudit(@Valid @RequestBody AddAuditDto auditDto){

        auditService.addAudit(auditDto);
        return  ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>("Audit créé avec succès",null));
    }

    @Operation(summary = "Modifier un audit", description = "Met à jour les informations d'un audit existant.")
    @PutMapping
    @PreAuthorize("hasRole('AUDITEUR')")
    public ResponseEntity<ApiResponse<String>> updateAudit(
            @Valid @RequestBody UpdateAuditDto dto) {

        auditService.updateAudit(dto);

        return ResponseEntity.ok(
                new ApiResponse<>("Audit modifié avec succès", null)
        );
    }

    @Operation(summary = "Obtenir un audit par ID", description = "Récupère les détails complets d'un audit.")
    @GetMapping("{id}")
    public ResponseEntity<ApiResponse<AuditDetailsDto>> getAuditById(@PathVariable Long id) {

        AuditDetailsDto dto = auditService.findById(id);

        return ResponseEntity.ok(
                new ApiResponse<>(null, dto)
        );
    }

    @Operation(summary = "Lister les audits accessibles", description = "Retourne les audits visibles par l'utilisateur connecté selon son rôle.")
    @GetMapping
    public ResponseEntity<List<AuditSummaryDto>> getAudits() {

        List<AuditSummaryDto> audits = auditService.findAll();

        return ResponseEntity.ok(audits);
    }

    @Operation(summary = "Lister mes audits de conversation", description = "Retourne les audits dans lesquels l'utilisateur connecté peut échanger via la messagerie.")
    @GetMapping("/me/chat")
    public ResponseEntity<ApiResponse<List<ChatAuditSummaryDto>>> getMyChatAudits() {
        List<ChatAuditSummaryDto> audits = auditService.getMyChatAudits();
        return ResponseEntity.ok(new ApiResponse<>("Audits de conversation recuperes avec succes", audits));
    }

    @Operation(summary = "Consulter un audit de conversation", description = "Retourne le résumé d'un audit de conversation si l'utilisateur connecté en est participant.")
    @GetMapping("/me/chat/{auditId}")
    public ResponseEntity<ApiResponse<ChatAuditSummaryDto>> getMyChatAuditById(@PathVariable Long auditId) {
        ChatAuditSummaryDto audit = auditService.getMyChatAuditById(auditId);
        return ResponseEntity.ok(new ApiResponse<>("Audit de conversation recupere avec succes", audit));
    }

    @Operation(summary = "Supprimer un audit", description = "Supprime un audit si l'utilisateur y a accès et si son statut le permet.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteAudit(@PathVariable Long id) {

        auditService.deleteAudit(id);

        return ResponseEntity.ok(
                new ApiResponse<>("Audit supprimé avec succès", null)
        );
    }
}
