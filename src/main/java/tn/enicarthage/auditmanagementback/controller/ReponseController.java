package tn.enicarthage.auditmanagementback.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.dto.Reponse.AddReponseDto;
import tn.enicarthage.auditmanagementback.dto.Reponse.UpdateReponseDto;
import tn.enicarthage.auditmanagementback.service.ReponseService;

@RestController
@RequestMapping("/reponses")
@Tag(name = "Réponses", description = "Endpoints de gestion des réponses aux questions d'audit")
public class ReponseController {

    private final ReponseService reponseService;

    public ReponseController(ReponseService reponseService) {
        this.reponseService = reponseService;
    }

    @Operation(summary = "Enregistrer une réponse", description = "Enregistre la réponse d'un audité pour une question d'audit en cours et calcule son score.")
    @PostMapping
    public ResponseEntity<ApiResponse<String>> addReponse(
            @Valid @RequestBody AddReponseDto dto) {

        reponseService.addReponse(dto);

        return ResponseEntity.ok(
                new ApiResponse<>("Réponse enregistrée avec succès", null)
        );
    }

    @Operation(summary = "Mettre à jour une réponse", description = "Met à jour la réponse d'un audité et recalcule le score global de l'audit.")
    @PutMapping
    public ResponseEntity<ApiResponse<String>> updateReponse(
            @Valid @RequestBody UpdateReponseDto dto) {

        reponseService.updateReponse(dto);

        return ResponseEntity.ok(
                new ApiResponse<>("Réponse mise à jour avec succès", null)
        );
    }
}
