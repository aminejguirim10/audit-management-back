package tn.enicarthage.auditmanagementback.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.dto.Option.AddOptionDto;
import tn.enicarthage.auditmanagementback.dto.Option.UpdateOptionDto;
import tn.enicarthage.auditmanagementback.service.OptionService;

@RestController
@RequestMapping("options")
@Tag(name = "Options", description = "Endpoints de gestion des options de questions")
public class OptionController {
    private final OptionService optionService;

    public OptionController(OptionService optionService) {
        this.optionService = optionService;
    }

    @Operation(summary = "Ajouter une option à une question", description = "Ajoute une option à une question non TRUE_FALSE d'un audit contrôlé par l'auditeur connecté.")
    @PostMapping("/question/{questionId}")
    @PreAuthorize("hasRole('AUDITEUR')")
    public ResponseEntity<ApiResponse<String>> addOption(
            @PathVariable Long questionId,
            @Valid @RequestBody AddOptionDto dto) {

        optionService.addOption(questionId, dto);

        return ResponseEntity.ok(
                new ApiResponse<>("Option ajoutée", null)
        );
    }

    @Operation(summary = "Modifier une option", description = "Met à jour le libellé d'une option liée à une question gérée par l'auditeur connecté.")
    @PutMapping
    @PreAuthorize("hasRole('AUDITEUR')")
    public ResponseEntity<ApiResponse<String>> updateOption(
            @Valid @RequestBody UpdateOptionDto dto) {

        optionService.updateOption(dto);

        return ResponseEntity.ok(
                new ApiResponse<>("Option modifiée avec succès", null)
        );
    }

    @Operation(summary = "Supprimer une option", description = "Supprime une option d'une questiont.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteOption(@PathVariable Long id) {

        optionService.deleteOption(id);

        return ResponseEntity.ok(
                new ApiResponse<>("Option supprimée", null)
        );
    }
}
