package tn.enicarthage.auditmanagementback.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.dto.Idea.AddIdeaDto;
import tn.enicarthage.auditmanagementback.dto.Idea.FindOneIdeaDto;
import tn.enicarthage.auditmanagementback.dto.Idea.IdeaStatusUpdateDto;
import tn.enicarthage.auditmanagementback.service.IdeaService;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/ideas")
@AllArgsConstructor
@Tag(name = "Idées", description = "Endpoints pour la création, la consultation et la mise à jour des idées")
public class IdeaController {
    private final IdeaService ideaService;

    @Operation(summary = "Créer une idée", description = "Permet à un étudiant authentifié de déposer une idée initialisée avec le statut ENCOURS.")
    @PostMapping
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<ApiResponse<Object>> addIdea(@Valid @RequestBody AddIdeaDto ideaDto){


        ideaService.addIdea(ideaDto);
        return  ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>("Idée créée avec succès",null));
    }

    @Operation(summary = "Consulter une idée", description = "Retourne le détail d'une idée avec ses votes, ses commentaires et son auteur.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FindOneIdeaDto>> getIdeaById(
            @PathVariable Long id) {

        FindOneIdeaDto idea = ideaService.getIdeaById(id);

        return ResponseEntity.ok(
                new ApiResponse<>("Idée récupérée avec succès", idea)
        );
    }

    @Operation(summary = "Lister toutes les idées", description = "Retourne l'ensemble des idées avec leur représentation consolidée.")
    @GetMapping
    public ResponseEntity<List<FindOneIdeaDto>> getIdeas() {

        List<FindOneIdeaDto> ideas = ideaService.getIdeas();

        return ResponseEntity.ok(ideas);
    }

    @Operation(summary = "Lister mes idées", description = "Retourne uniquement les idées créées par l'étudiant connecté.")
    @GetMapping("/mine")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<List<FindOneIdeaDto>> getMyIdeas() {
        List<FindOneIdeaDto> ideas = ideaService.getIdeasByCurrentStudent();
        return ResponseEntity.ok(ideas);
    }

    @Operation(summary = "Mettre à jour le statut d'une idée", description = "Permet à un auditeur du même département, ou à un administrateur, de faire évoluer le statut d'une idée.")
    @PutMapping("/status")
    @PreAuthorize("hasRole('AUDITEUR')")
    public ResponseEntity<ApiResponse<Void>> updateIdeaStatus(
            @Valid @RequestBody IdeaStatusUpdateDto dto) {

        ideaService.updateIdeaStatus(dto);

        return ResponseEntity.ok(
                new ApiResponse<>("Idée mise à jour avec succès", null)
        );
    }
}
