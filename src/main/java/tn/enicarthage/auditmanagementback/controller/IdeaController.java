package tn.enicarthage.auditmanagementback.controller;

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
public class IdeaController {
    private final IdeaService ideaService;
    @PostMapping
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<ApiResponse<Object>> addIdea(@Valid @RequestBody AddIdeaDto ideaDto){


        ideaService.addIdea(ideaDto);
        return  ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>("Idée créée avec succès",null));
    }
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FindOneIdeaDto>> getIdeaById(
            @PathVariable Long id) {

        FindOneIdeaDto idea = ideaService.getIdeaById(id);

        return ResponseEntity.ok(
                new ApiResponse<>("Idée récupérée avec succès", idea)
        );
    }
    @GetMapping
    public ResponseEntity<List<FindOneIdeaDto>> getIdeas() {

        List<FindOneIdeaDto> ideas = ideaService.getIdeas();

        return ResponseEntity.ok(ideas);
    }
    @GetMapping("/mine")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<List<FindOneIdeaDto>> getMyIdeas() {
        List<FindOneIdeaDto> ideas = ideaService.getIdeasByCurrentStudent();
        return ResponseEntity.ok(ideas);
    }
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
