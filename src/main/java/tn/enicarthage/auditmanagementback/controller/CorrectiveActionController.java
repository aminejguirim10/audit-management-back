package tn.enicarthage.auditmanagementback.controller;


import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.dto.CorrectiveAction.AuditCorrectiveActionsDto;
import tn.enicarthage.auditmanagementback.dto.CorrectiveAction.AddCorrectiveActionDto;
import tn.enicarthage.auditmanagementback.service.CorrectiveActionService;

import java.util.List;

@RestController
@RequestMapping("/corrective-actions")
@AllArgsConstructor
public class CorrectiveActionController {
    private final CorrectiveActionService correctiveActionService;

    @PostMapping("/audits/{auditId}")
    public ResponseEntity<ApiResponse<Object>> addCorrectiveAction(
            @PathVariable Long auditId,
            @Valid @RequestBody AddCorrectiveActionDto correctiveActionDto) {

        correctiveActionService.addCorrectiveAction(auditId, correctiveActionDto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Action corrective creee avec succes", null));
    }

    @GetMapping("/audite/me")
    public ResponseEntity<ApiResponse<List<AuditCorrectiveActionsDto>>> getCurrentAuditeCorrectiveActions() {
        List<AuditCorrectiveActionsDto> correctiveActions = correctiveActionService.getCorrectiveActionsForCurrentAudite();

        return ResponseEntity.ok(
                new ApiResponse<>("Actions correctives de l'audité récupérées avec succès", correctiveActions)
        );
    }
}
