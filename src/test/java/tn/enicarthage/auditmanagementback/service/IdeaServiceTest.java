package tn.enicarthage.auditmanagementback.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import tn.enicarthage.auditmanagementback.dto.Idea.AddIdeaDto;
import tn.enicarthage.auditmanagementback.dto.Idea.CommentSummaryDto;
import tn.enicarthage.auditmanagementback.dto.Idea.FindOneIdeaDto;
import tn.enicarthage.auditmanagementback.dto.Idea.IdeaStatusUpdateDto;
import tn.enicarthage.auditmanagementback.model.Auditeur;
import tn.enicarthage.auditmanagementback.model.CategoryIdea;
import tn.enicarthage.auditmanagementback.model.Comment;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.Etudiant;
import tn.enicarthage.auditmanagementback.model.Idea;
import tn.enicarthage.auditmanagementback.model.IdeaStatus;
import tn.enicarthage.auditmanagementback.model.Role;
import tn.enicarthage.auditmanagementback.model.User;
import tn.enicarthage.auditmanagementback.model.Vote;
import tn.enicarthage.auditmanagementback.repository.EtudiantRepository;
import tn.enicarthage.auditmanagementback.repository.IdeaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class IdeaServiceTest {

    @Mock
    private IdeaRepository ideaRepository;

    @Mock
    private EtudiantRepository etudiantRepository;

    private IdeaService ideaService;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        ideaService = new IdeaService(ideaRepository, etudiantRepository);
    }

    @AfterEach
    void tearDown() throws Exception {
        SecurityContextHolder.clearContext();
        mocks.close();
    }

    @Test
    void addIdeaShouldPersistIdeaForAuthenticatedStudent() {
        Etudiant student = student(10L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", Department.INFORMATIQUE);
        AddIdeaDto dto = new AddIdeaDto("Plateforme de suivi des absences", "Digitaliser le suivi des absences des etudiants", CategoryIdea.SERVICES, Department.INFORMATIQUE);

        setCurrentUser(student);
        when(ideaRepository.save(any(Idea.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ideaService.addIdea(dto);

        verify(ideaRepository).save(any(Idea.class));
    }

    @Test
    void addIdeaShouldRejectAnonymousUser() {
        AddIdeaDto dto = new AddIdeaDto("Plateforme de suivi des absences", "Digitaliser le suivi des absences des etudiants", CategoryIdea.SERVICES, Department.INFORMATIQUE);

        assertThrows(AuthenticationCredentialsNotFoundException.class, () -> ideaService.addIdea(dto));
        verifyNoInteractions(ideaRepository);
    }

    @Test
    void addIdeaShouldRejectNonStudentUser() {
        Auditeur auditeur = auditeur(11L, "Yassine Trabelsi", "yassine.trabelsi@enicar.ucar.tn", Department.INFORMATIQUE);
        AddIdeaDto dto = new AddIdeaDto("Plateforme de suivi des absences", "Digitaliser le suivi des absences des etudiants", CategoryIdea.SERVICES, Department.INFORMATIQUE);

        setCurrentUser(auditeur);

        assertThrows(AccessDeniedException.class, () -> ideaService.addIdea(dto));
        verifyNoInteractions(ideaRepository);
    }

    @Test
    void getIdeaByIdShouldMapVotesAndComments() {
        Etudiant commenter = student(20L, "Sarra Ben Salah", "sarra.bensalah@enicar.ucar.tn", Department.ELECTRIQUE);
        Idea idea = idea(1L, "Gestion des salles de cours", "Reservation des salles et laboratoires", CategoryIdea.ACADEMIQUE, IdeaStatus.ENCOURS, Department.INFORMATIQUE, student(10L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", Department.INFORMATIQUE));
        idea.setVotes(List.of(new Vote(), new Vote()));
        idea.setComments(List.of(
            comment(1L, "La reservation des salles doit etre centralisee", LocalDate.of(2026, 4, 1), commenter),
            comment(2L, "Il faut aussi couvrir les laboratoires", LocalDate.of(2026, 4, 2), commenter)
        ));

        when(ideaRepository.findById(1L)).thenReturn(Optional.of(idea));

        FindOneIdeaDto result = ideaService.getIdeaById(1L);

        assertEquals(new FindOneIdeaDto(
            1L,
            "Gestion des salles de cours",
            "Reservation des salles et laboratoires",
                CategoryIdea.ACADEMIQUE,
                IdeaStatus.ENCOURS,
                Department.INFORMATIQUE,
                2,
                List.of(
                        new CommentSummaryDto("La reservation des salles doit etre centralisee", LocalDate.of(2026, 4, 1), "Sarra Ben Salah"),
                        new CommentSummaryDto("Il faut aussi couvrir les laboratoires", LocalDate.of(2026, 4, 2), "Sarra Ben Salah")
                ),
                "Mohamed Amine Jguirim",
                false
        ), result);
    }

    @Test
    void getIdeasByCurrentStudentShouldReturnOwnedIdeas() {
                Etudiant student = student(10L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", Department.INFORMATIQUE);
                Idea firstIdea = idea(1L, "Plateforme de suivi des absences", "Description 1", CategoryIdea.SERVICES, IdeaStatus.ENCOURS, Department.INFORMATIQUE, student);
                Idea secondIdea = idea(2L, "Reservation des salles", "Description 2", CategoryIdea.AUTRES, IdeaStatus.ACCEPTE, Department.INFORMATIQUE, student);

        setCurrentUser(student);
        when(ideaRepository.findByEtudiant(student)).thenReturn(List.of(firstIdea, secondIdea));

        List<FindOneIdeaDto> result = ideaService.getIdeasByCurrentStudent();

        assertEquals(2, result.size());
        assertEquals("Plateforme de suivi des absences", result.get(0).title());
        assertEquals("Reservation des salles", result.get(1).title());
    }

    @Test
    void getIdeasShouldReturnAllMappedIdeas() {
        Etudiant student = student(10L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", Department.INFORMATIQUE);
        Idea firstIdea = idea(1L, "Plateforme de suivi des absences", "Description 1", CategoryIdea.SERVICES, IdeaStatus.ENCOURS, Department.INFORMATIQUE, student);
        Idea secondIdea = idea(2L, "Reservation des salles", "Description 2", CategoryIdea.AUTRES, IdeaStatus.ACCEPTE, Department.INFORMATIQUE, student);

        when(ideaRepository.findAll()).thenReturn(List.of(firstIdea, secondIdea));

        List<FindOneIdeaDto> result = ideaService.getIdeas();

        assertEquals(2, result.size());
        assertEquals("Plateforme de suivi des absences", result.get(0).title());
        assertEquals("Reservation des salles", result.get(1).title());
    }

    @Test
    void updateIdeaStatusShouldAllowAuditeurOfSameDepartment() {
        Auditeur auditeur = auditeur(11L, "Yassine Trabelsi", "yassine.trabelsi@enicar.ucar.tn", Department.INFORMATIQUE);
        Idea idea = idea(1L, "Gestion des salles de cours", "Reservation des salles et laboratoires", CategoryIdea.SERVICES, IdeaStatus.ENCOURS, Department.INFORMATIQUE, student(10L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", Department.INFORMATIQUE));
        IdeaStatusUpdateDto dto = new IdeaStatusUpdateDto(1L, IdeaStatus.ACCEPTE);

        setCurrentUser(auditeur);
        when(ideaRepository.findById(1L)).thenReturn(Optional.of(idea));
        when(ideaRepository.save(any(Idea.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ideaService.updateIdeaStatus(dto);

        assertEquals(IdeaStatus.ACCEPTE, idea.getStatus());
        verify(ideaRepository).save(idea);
    }

    @Test
    void updateIdeaStatusShouldAllowAdmin() {
        User admin = admin(99L, "Nadia Ben Ali", "nadia.benali@enicar.ucar.tn", Department.INFORMATIQUE);
        Idea idea = idea(1L, "Gestion des salles de cours", "Reservation des salles et laboratoires", CategoryIdea.SERVICES, IdeaStatus.ENCOURS, Department.ELECTRIQUE, student(10L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", Department.ELECTRIQUE));
        IdeaStatusUpdateDto dto = new IdeaStatusUpdateDto(1L, IdeaStatus.REJETE);

        setCurrentUser(admin);
        when(ideaRepository.findById(1L)).thenReturn(Optional.of(idea));
        when(ideaRepository.save(any(Idea.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ideaService.updateIdeaStatus(dto);

        assertEquals(IdeaStatus.REJETE, idea.getStatus());
    }

    @Test
    void updateIdeaStatusShouldRejectAuditeurFromDifferentDepartment() {
        Auditeur auditeur = auditeur(11L, "Yassine Trabelsi", "yassine.trabelsi@enicar.ucar.tn", Department.INFORMATIQUE);
        Idea idea = idea(1L, "Gestion des salles de cours", "Reservation des salles et laboratoires", CategoryIdea.SERVICES, IdeaStatus.ENCOURS, Department.ELECTRIQUE, student(10L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", Department.ELECTRIQUE));
        IdeaStatusUpdateDto dto = new IdeaStatusUpdateDto(1L, IdeaStatus.ACCEPTE);

        setCurrentUser(auditeur);
        when(ideaRepository.findById(1L)).thenReturn(Optional.of(idea));

        assertThrows(AccessDeniedException.class, () -> ideaService.updateIdeaStatus(dto));
        verify(ideaRepository, never()).save(any());
    }

    private void setCurrentUser(User user) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, "password", user.getAuthorities())
        );
    }

    private Etudiant student(Long id, String name, String email, Department department) {
        return Etudiant.builder()
                .id(id)
                .name(name)
                .email(email)
                .password("encoded")
                .phoneNumber("20123456")
                .department(department)
                .role(Role.ETUDIANT)
                .build();
    }

    private Auditeur auditeur(Long id, String name, String email, Department department) {
        return Auditeur.builder()
                .id(id)
                .name(name)
                .email(email)
                .password("encoded")
                .phoneNumber("52123456")
                .department(department)
                .role(Role.AUDITEUR)
                .build();
    }

    private User admin(Long id, String name, String email, Department department) {
        return tn.enicarthage.auditmanagementback.model.Admin.builder()
                .id(id)
                .name(name)
                .email(email)
                .password("encoded")
                .phoneNumber("91234567")
                .department(department)
                .role(Role.ADMIN)
                .build();
    }

    private Idea idea(Long id, String title, String description, CategoryIdea category, IdeaStatus status, Department department, Etudiant student) {
        Idea idea = new Idea();
        idea.setId(id);
        idea.setTitle(title);
        idea.setDescription(description);
        idea.setCategory(category);
        idea.setStatus(status);
        idea.setDepartment(department);
        idea.setEtudiant(student);
        return idea;
    }

    private Comment comment(Long id, String content, LocalDate createdAt, Etudiant student) {
        Comment comment = new Comment();
        comment.setId(id);
        comment.setContent(content);
        comment.setCreatedAt(createdAt);
        comment.setEtudiant(student);
        return comment;
    }
}