package tn.enicarthage.auditmanagementback.service;

import org.springframework.stereotype.Service;
import tn.enicarthage.auditmanagementback.dto.Vote.AddVoteDto;
import tn.enicarthage.auditmanagementback.exception.IdeaNotFoundException;
import tn.enicarthage.auditmanagementback.exception.StudentNotFoundException;
import tn.enicarthage.auditmanagementback.model.Etudiant;
import tn.enicarthage.auditmanagementback.model.Idea;
import tn.enicarthage.auditmanagementback.model.Vote;
import tn.enicarthage.auditmanagementback.repository.EtudiantRepository;
import tn.enicarthage.auditmanagementback.repository.IdeaRepository;
import tn.enicarthage.auditmanagementback.repository.VoteRepository;

import java.util.Optional;

@Service
public class VoteService {
    private final VoteRepository voteRepository;
    private final EtudiantRepository etudiantRepository;
    private final IdeaRepository ideaRepository;

    public VoteService(VoteRepository voteRepository, EtudiantRepository etudiantRepository, IdeaRepository ideaRepository) {
        this.voteRepository = voteRepository;
        this.etudiantRepository = etudiantRepository;
        this.ideaRepository = ideaRepository;
    }
    public void toggleVote(AddVoteDto dto) {

        Etudiant etudiant = etudiantRepository.findById(dto.studentId())
                .orElseThrow(() -> new StudentNotFoundException("Etudiant n'existe pas"));

        Idea idea = ideaRepository.findById(dto.ideaId())
                .orElseThrow(() -> new IdeaNotFoundException("Idée n'existe pas"));

        Optional<Vote> existingVote =
                voteRepository.findByEtudiantIdAndIdeaId(dto.studentId(), dto.ideaId());

        if (existingVote.isPresent()) {
            //  UNLIKE (supprimer vote)
            voteRepository.delete(existingVote.get());
        } else {
            //  LIKE (ajouter vote)
            Vote vote = Vote.builder()
                    .etudiant(etudiant)
                    .idea(idea)
                    .build();

            voteRepository.save(vote);
        }
    }
}
