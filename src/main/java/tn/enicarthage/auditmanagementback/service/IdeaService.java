package tn.enicarthage.auditmanagementback.service;

import org.springframework.stereotype.Service;
import tn.enicarthage.auditmanagementback.dto.Idea.AddIdeaDto;
import tn.enicarthage.auditmanagementback.dto.Idea.CommentSummaryDto;
import tn.enicarthage.auditmanagementback.dto.Idea.FindOneIdeaDto;
import tn.enicarthage.auditmanagementback.dto.Idea.IdeaStatusUpdateDto;
import tn.enicarthage.auditmanagementback.exception.IdeaNotFoundException;
import tn.enicarthage.auditmanagementback.exception.StudentNotFoundException;
import tn.enicarthage.auditmanagementback.model.*;
import tn.enicarthage.auditmanagementback.repository.EtudiantRepository;
import tn.enicarthage.auditmanagementback.repository.IdeaRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import tn.enicarthage.auditmanagementback.security.util.SecurityUtils;
import java.util.List;

@Service
public class IdeaService {
    private final IdeaRepository ideaRepository;
    private final EtudiantRepository etudiantRepository;
    public IdeaService(IdeaRepository ideaRepository, EtudiantRepository etudiantRepository) {
        this.ideaRepository = ideaRepository;
        this.etudiantRepository = etudiantRepository;
    }
    public void addIdea(AddIdeaDto ideaDto)  {
        User user = SecurityUtils.getCurrentUser();
        if (user == null) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifié");
        }
        if (!(user instanceof Etudiant)) {
            throw new AccessDeniedException("Seul un étudiant authentifié peut créer une idée");
        }
        Etudiant etudiant = (Etudiant) user;
        Idea idea= Idea.builder().title(ideaDto.title())
                .description(ideaDto.description())
                .category(ideaDto.category())
                .status(IdeaStatus.ENCOURS)
                .department(ideaDto.department())
                .etudiant(etudiant)
                .build();



            ideaRepository.save(idea);
    }

    public FindOneIdeaDto getIdeaById(Long id) {

        Idea idea = ideaRepository.findById(id)
                .orElseThrow(() -> new IdeaNotFoundException("Idée n'existe pas"));

        return mapToDto(idea);
    }
    public List<FindOneIdeaDto> getIdeasByCurrentStudent() {
        User user = SecurityUtils.getCurrentUser();
        Etudiant etudiant = (Etudiant) user;
        return ideaRepository.findByEtudiant(etudiant)
                .stream()
                .map(this::mapToDto)
                .toList();
    }


    //Mapping Entity → DTO
    private FindOneIdeaDto mapToDto(Idea idea) {
        User currentUser = SecurityUtils.getCurrentUser();
        boolean isVoted = false;
        if (currentUser instanceof Etudiant etudiant) {
            isVoted = idea.getVotes() != null && idea.getVotes().stream()
                    .anyMatch(v -> v.getEtudiant().getId().equals(etudiant.getId()));
        }

        return new FindOneIdeaDto(
                idea.getId(),
                idea.getTitle(),
                idea.getDescription(),
                idea.getCategory(),
                idea.getStatus(),
                idea.getDepartment(),
                idea.getVotes() != null ? idea.getVotes().size() : 0,
                idea.getComments() != null ?
                        idea.getComments().stream()
                                .map(comment -> new CommentSummaryDto(
                                        comment.getContent(),
                                        comment.getCreatedAt(),
                                        comment.getEtudiant().getName()
                                ))
                                .toList()
                        : List.of(),
                idea.getEtudiant() != null ? idea.getEtudiant().getName() : null,
                isVoted
        );
    }
    public List<FindOneIdeaDto> getIdeas() {

        return ideaRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .toList();
    }
    public void updateIdeaStatus(IdeaStatusUpdateDto dto) {

        Idea idea = ideaRepository.findById(dto.ideaId())
                .orElseThrow(() -> new IdeaNotFoundException("Idee n'existe pas"));
        User currentUser = SecurityUtils.getCurrentUser();
        if (currentUser == null) {
            throw new AccessDeniedException("L'utilisateur n'est pas authentifié");
        }

        if (currentUser instanceof Auditeur auditeur) {
            if (idea.getDepartment() == null || auditeur.getDepartment() == null || !idea.getDepartment().equals(auditeur.getDepartment())) {
                throw new AccessDeniedException("Vous ne pouvez modifier que le statut des idées de votre département");
            }
        } else if (!SecurityUtils.hasRole("ADMIN")) {
            throw new AccessDeniedException("Accès refusé");
        }
        idea.setStatus(dto.status());

        ideaRepository.save(idea);
    }
}
