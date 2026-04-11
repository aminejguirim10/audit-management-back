package tn.enicarthage.auditmanagementback.service;

import org.springframework.stereotype.Service;
import tn.enicarthage.auditmanagementback.dto.Idea.AddIdeaDto;
import tn.enicarthage.auditmanagementback.dto.Idea.CommentSummaryDto;
import tn.enicarthage.auditmanagementback.dto.Idea.FindOneIdeaDto;
import tn.enicarthage.auditmanagementback.dto.Idea.IdeaStatusUpdateDto;
import tn.enicarthage.auditmanagementback.exception.IdeaNotFoundException;
import tn.enicarthage.auditmanagementback.exception.StudentNotFoundException;
import tn.enicarthage.auditmanagementback.model.Etudiant;
import tn.enicarthage.auditmanagementback.model.Idea;
import tn.enicarthage.auditmanagementback.model.IdeaStatus;
import tn.enicarthage.auditmanagementback.repository.EtudiantRepository;
import tn.enicarthage.auditmanagementback.repository.IdeaRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import tn.enicarthage.auditmanagementback.model.User;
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
        Etudiant etudiant = resolveStudent();
        Idea idea= Idea.builder().title(ideaDto.title())
                .description(ideaDto.description())
                .category(ideaDto.category())
                .status(IdeaStatus.ENCOURS)
                .department(ideaDto.department())
                .etudiant(etudiant)
                .build();



            ideaRepository.save(idea);
    }
    private Etudiant resolveStudent() {
        if (!SecurityUtils.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifié");
        }

        User currentUser = SecurityUtils.getCurrentUser();
        if (currentUser instanceof Etudiant currentEtudiant) {
            return etudiantRepository.findById(currentEtudiant.getId())
                    .orElseThrow(() -> new StudentNotFoundException("Etudiant authentifié introuvable"));
        }

        throw new AccessDeniedException("Seul un étudiant authentifié peut créer une idée");
    }
    public FindOneIdeaDto getIdeaById(Long id) {

        Idea idea = ideaRepository.findById(id)
                .orElseThrow(() -> new IdeaNotFoundException("Idée n'existe pas"));

        return mapToDto(idea);
    }


    //Mapping Entity → DTO
    private FindOneIdeaDto mapToDto(Idea idea) {

        return new FindOneIdeaDto(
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
                idea.getEtudiant() != null ? idea.getEtudiant().getName() : null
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

        idea.setStatus(dto.status());

        ideaRepository.save(idea);
    }
}
