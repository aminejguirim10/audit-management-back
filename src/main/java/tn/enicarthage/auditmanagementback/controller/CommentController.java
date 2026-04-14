package tn.enicarthage.auditmanagementback.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.dto.Comment.AddCommentDto;
import tn.enicarthage.auditmanagementback.dto.Idea.CommentSummaryDto;
import tn.enicarthage.auditmanagementback.model.Comment;
import tn.enicarthage.auditmanagementback.model.Idea;
import tn.enicarthage.auditmanagementback.repository.IdeaRepository;
import tn.enicarthage.auditmanagementback.service.CommentService;

import java.util.List;


@RestController
@RequestMapping("/comments")
@AllArgsConstructor
public class CommentController {
    private final CommentService commentService;

    @PostMapping
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<ApiResponse<Object>> addComment(@Valid @RequestBody AddCommentDto commentDto)
    {
        commentService.addComment(commentDto);
        return  ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>("Commentaire crée avec succès",null));
    }
    @GetMapping("/ideas/{ideaId}")
    public ResponseEntity<ApiResponse<List<CommentSummaryDto>>> getCommentsByIdea(
            @PathVariable Long ideaId) {


        List<CommentSummaryDto> comments = commentService.getCommentsByIdea(ideaId);

        return ResponseEntity.ok(
                new ApiResponse<>("Commentaires affichés avec succès", comments)
        );
    }
    // A ajouer : Empêcher un étudiant de supprimer un commentaire qui n’est pas le sien a l'aide de JWT/security
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ETUDIANT')or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteComment(@PathVariable Long id) {

        commentService.deleteComment(id);

        return ResponseEntity.ok(
                new ApiResponse<>("Commentaire supprimé avec succès", null)
        );
    }

}
