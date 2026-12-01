package tn.enicarthage.auditmanagementback.service.unit;

// TU-F-08 : Bascule de vote (vote / annulation). Responsable : Fares
// ADAPTER : noms des repositories et methodes de recherche de vote

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import tn.enicarthage.auditmanagementback.dto.Vote.AddVoteDto;
import tn.enicarthage.auditmanagementback.model.Etudiant;
import tn.enicarthage.auditmanagementback.model.Idea;
import tn.enicarthage.auditmanagementback.model.Role;
import tn.enicarthage.auditmanagementback.model.Vote;
import tn.enicarthage.auditmanagementback.repository.IdeaRepository;
import tn.enicarthage.auditmanagementback.repository.VoteRepository;
import tn.enicarthage.auditmanagementback.service.VoteService;

@ExtendWith(MockitoExtension.class)
class VoteServiceTest {

    @Mock VoteRepository voteRepository;
    @Mock IdeaRepository ideaRepository;
    @InjectMocks VoteService voteService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("TU-F-08 - 1er appel : vote enregistre ; 2e appel : vote retire")
    void vote_bascule() {
        Etudiant etudiant = new Etudiant();
        etudiant.setId(10L);
        etudiant.setRole(Role.ETUDIANT);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(etudiant, null, etudiant.getAuthorities()));

        Idea idea = new Idea();
        idea.setId(1L);
        when(ideaRepository.findById(1L)).thenReturn(Optional.of(idea));

        // 1er appel : aucun vote existant
        Vote existingVote = new Vote();
        when(voteRepository.findByEtudiantIdAndIdeaId(10L, 1L))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(existingVote));

        voteService.toggleVote(new AddVoteDto(1L));
        verify(voteRepository, times(1)).save(any(Vote.class));
        verify(voteRepository, never()).delete(any(Vote.class));

        voteService.toggleVote(new AddVoteDto(1L));
        verify(voteRepository, times(1)).delete(any(Vote.class)); // vote annule
        verify(voteRepository, times(1)).save(any(Vote.class));   // pas de double vote
    }
}
