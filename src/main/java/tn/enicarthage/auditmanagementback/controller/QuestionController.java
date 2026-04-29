package tn.enicarthage.auditmanagementback.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.dto.Question.AddQuestionDto;
import tn.enicarthage.auditmanagementback.dto.Question.UpdateQuestionDto;
import tn.enicarthage.auditmanagementback.service.QuestionService;

@RestController
@RequestMapping("/questions")
@Tag(name = "Questions", description = "Endpoints de gestion des questions d'audit")
public class QuestionController {
    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @Operation(summary = "Ajouter une question à un audit", description = "Ajoute une question à un audit géré par l'auditeur connecté.")
    @PostMapping("/audit/{auditId}")
    @PreAuthorize("hasRole('AUDITEUR')")
    public ResponseEntity<ApiResponse<String>> addQuestion(
            @PathVariable Long auditId,
            @Valid @RequestBody AddQuestionDto questionDto) {

        questionService.addQuestion(auditId, questionDto);

        return ResponseEntity.ok(
                new ApiResponse<>("Question ajoutée", null)
        );
    }

    @Operation(summary = "Modifier une question", description = "Met à jour le titre ou le type d'une question appartenant à un audit de l'auditeur connecté.")
    @PutMapping
    @PreAuthorize("hasRole('AUDITEUR')")
    public ResponseEntity<ApiResponse<String>> updateQuestion(
            @Valid @RequestBody UpdateQuestionDto dto) {

        questionService.updateQuestion(dto);

        return ResponseEntity.ok(
                new ApiResponse<>("Question modifiée avec succès", null)
        );
    }

    @Operation(summary = "Supprimer une question", description = "Supprime une question tant que l'audit associé n'est ni en cours ni terminé.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteQuestion(@PathVariable Long id) {

        questionService.deleteQuestion(id);

        return ResponseEntity.ok(
                new ApiResponse<>("Question supprimée", null)
        );
    }
}
