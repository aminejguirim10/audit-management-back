package tn.enicarthage.auditmanagementback.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.dto.Vote.AddVoteDto;
import tn.enicarthage.auditmanagementback.service.VoteService;

@RestController
@AllArgsConstructor
@Tag(name = "Votes", description = "Endpoint pour voter ou retirer son vote sur une idée")
public class VoteController {
    private final VoteService voteService;

    @Operation(summary = "Basculer un vote", description = "Ajoute le vote de l'étudiant connecté sur une idée, ou le retire s'il existe déjà.")
    @PostMapping("/votes/toggle")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<ApiResponse<Void>> toggleVote(
            @Valid @RequestBody AddVoteDto dto) {

        voteService.toggleVote(dto);

        return ResponseEntity.ok(
                new ApiResponse<>("Vote mis à jour avec succès", null)
        );
    }
}
