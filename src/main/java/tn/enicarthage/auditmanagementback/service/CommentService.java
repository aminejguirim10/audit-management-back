package tn.enicarthage.auditmanagementback.service;


import org.springframework.stereotype.Service;
import tn.enicarthage.auditmanagementback.dto.Comment.AddCommentDto;
import tn.enicarthage.auditmanagementback.dto.Idea.CommentSummaryDto;
import tn.enicarthage.auditmanagementback.exception.CommentNotFoundException;
import tn.enicarthage.auditmanagementback.exception.IdeaNotFoundException;
import tn.enicarthage.auditmanagementback.exception.StudentNotFoundException;
import tn.enicarthage.auditmanagementback.model.Comment;
import tn.enicarthage.auditmanagementback.model.Etudiant;
import tn.enicarthage.auditmanagementback.model.Idea;
import tn.enicarthage.auditmanagementback.repository.CommentRepository;
import tn.enicarthage.auditmanagementback.repository.EtudiantRepository;
import tn.enicarthage.auditmanagementback.repository.IdeaRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final EtudiantRepository etudiantRepository;
    private final IdeaRepository ideaRepository;
    public CommentService(CommentRepository commentRepository, EtudiantRepository etudiantRepository, IdeaRepository ideaRepository) {
        this.commentRepository = commentRepository;
        this.etudiantRepository = etudiantRepository;
        this.ideaRepository = ideaRepository;
    }


    public void addComment(AddCommentDto commentDto) {

        Etudiant etudiant = etudiantRepository.findById(commentDto.studentId())
                .orElseThrow(() -> new StudentNotFoundException("Etudiant n'existe pas"));

        Idea idea = ideaRepository.findById(commentDto.ideaId())
                .orElseThrow(() -> new IdeaNotFoundException("Idee n'existe pas"));

        Comment comment = Comment.builder()
                .content(commentDto.content())
                .createdAt(LocalDate.now())
                .etudiant(etudiant)
                .idea(idea)
                .build();

        commentRepository.save(comment);
    }

    public List<CommentSummaryDto> getCommentsByIdea(Long ideaId) {
        Idea idea = ideaRepository.findById(ideaId)
                .orElseThrow(() -> new IdeaNotFoundException("Idée n'existe pas"));
        return commentRepository.findByIdeaId(ideaId)
                .stream()
                .map(comment -> new CommentSummaryDto(
                        comment.getContent(),
                        comment.getCreatedAt(),
                        comment.getEtudiant().getName()
                ))
                .toList();
    }
    // A ajouer : Empêcher un étudiant de supprimer un commentaire qui n’est pas le sien a l'aide de JWT/security
    public void deleteComment(Long id) {

        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new CommentNotFoundException("Commentaire n'existe pas"));

        commentRepository.delete(comment);
    }
}
