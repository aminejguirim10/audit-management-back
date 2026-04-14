package tn.enicarthage.auditmanagementback.controller;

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
public class VoteController {
    private final VoteService voteService;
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
