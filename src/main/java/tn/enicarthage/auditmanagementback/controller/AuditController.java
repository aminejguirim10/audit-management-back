package tn.enicarthage.auditmanagementback.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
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
import tn.enicarthage.auditmanagementback.dto.Idea.AddIdeaDto;
import tn.enicarthage.auditmanagementback.service.AuditService;
import tn.enicarthage.auditmanagementback.service.IdeaService;

import java.util.List;

@RestController
@RequestMapping("/audits")
@AllArgsConstructor
public class AuditController {
    private final AuditService auditService;
    @PostMapping
    @PreAuthorize("hasRole('AUDITEUR')")
    public ResponseEntity<ApiResponse<Object>> addAudit(@Valid @RequestBody AddAuditDto auditDto){

        auditService.addAudit(auditDto);
        return  ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>("Audit créé avec succès",null));
    }
    @PutMapping
    @PreAuthorize("hasRole('AUDITEUR')")
    public ResponseEntity<ApiResponse<String>> updateAudit(
            @Valid @RequestBody UpdateAuditDto dto) {

        auditService.updateAudit(dto);

        return ResponseEntity.ok(
                new ApiResponse<>("Audit modifié avec succès", null)
        );
    }
    @GetMapping("{id}")
    public ResponseEntity<ApiResponse<AuditDetailsDto>> getAuditById(@PathVariable Long id) {

        AuditDetailsDto dto = auditService.findById(id);

        return ResponseEntity.ok(
                new ApiResponse<>(null, dto)
        );
    }
    @GetMapping
    public ResponseEntity<List<AuditSummaryDto>> getAudits() {

        List<AuditSummaryDto> audits = auditService.findAll();

        return ResponseEntity.ok(audits);
    }

    @GetMapping("/me/chat")
    public ResponseEntity<ApiResponse<List<ChatAuditSummaryDto>>> getMyChatAudits() {
        List<ChatAuditSummaryDto> audits = auditService.getMyChatAudits();
        return ResponseEntity.ok(new ApiResponse<>("Audits de conversation recuperes avec succes", audits));
    }

    @GetMapping("/me/chat/{auditId}")
    public ResponseEntity<ApiResponse<ChatAuditSummaryDto>> getMyChatAuditById(@PathVariable Long auditId) {
        ChatAuditSummaryDto audit = auditService.getMyChatAuditById(auditId);
        return ResponseEntity.ok(new ApiResponse<>("Audit de conversation recupere avec succes", audit));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteAudit(@PathVariable Long id) {

        auditService.deleteAudit(id);

        return ResponseEntity.ok(
                new ApiResponse<>("Audit supprimé avec succès", null)
        );
    }
}
