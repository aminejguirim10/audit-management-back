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
import tn.enicarthage.auditmanagementback.dto.Comment.AddCommentDto;
import tn.enicarthage.auditmanagementback.dto.Idea.CommentSummaryDto;
import tn.enicarthage.auditmanagementback.model.Admin;
import tn.enicarthage.auditmanagementback.model.Auditeur;
import tn.enicarthage.auditmanagementback.model.CategoryIdea;
import tn.enicarthage.auditmanagementback.model.Comment;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.Etudiant;
import tn.enicarthage.auditmanagementback.model.Idea;
import tn.enicarthage.auditmanagementback.model.IdeaStatus;
import tn.enicarthage.auditmanagementback.model.Role;
import tn.enicarthage.auditmanagementback.model.User;
import tn.enicarthage.auditmanagementback.repository.CommentRepository;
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

class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private EtudiantRepository etudiantRepository;

    @Mock
    private IdeaRepository ideaRepository;

    private CommentService commentService;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        commentService = new CommentService(commentRepository, etudiantRepository, ideaRepository);
    }

    @AfterEach
    void tearDown() throws Exception {
        SecurityContextHolder.clearContext();
        mocks.close();
    }

    @Test
    void addCommentShouldPersistCommentForStudent() {
        Etudiant student = student(10L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", Department.INFORMATIQUE);
        Idea idea = idea(1L, "Gestion des salles de cours", CategoryIdea.SERVICES, IdeaStatus.ENCOURS, Department.INFORMATIQUE, student);
        AddCommentDto dto = new AddCommentDto("Amelioration du suivi des absences", 1L);

        setCurrentUser(student);
        when(ideaRepository.findById(1L)).thenReturn(Optional.of(idea));
        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        commentService.addComment(dto);

        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void addCommentShouldRejectAnonymousUser() {
        AddCommentDto dto = new AddCommentDto("Amelioration du suivi des absences", 1L);

        assertThrows(AuthenticationCredentialsNotFoundException.class, () -> commentService.addComment(dto));
        verifyNoInteractions(ideaRepository, commentRepository);
    }

    @Test
    void addCommentShouldRejectNonStudentUser() {
        Auditeur auditeur = auditeur(11L, "Yassine Trabelsi", "yassine.trabelsi@enicar.ucar.tn", Department.INFORMATIQUE);
        AddCommentDto dto = new AddCommentDto("Amelioration du suivi des absences", 1L);

        setCurrentUser(auditeur);

        assertThrows(AccessDeniedException.class, () -> commentService.addComment(dto));
        verifyNoInteractions(ideaRepository, commentRepository);
    }

    @Test
    void getCommentsByIdeaShouldMapComments() {
        Etudiant author = student(20L, "Sarra Ben Salah", "sarra.bensalah@enicar.ucar.tn", Department.ELECTRIQUE);
        Idea idea = idea(1L, "Gestion des salles de cours", CategoryIdea.SERVICES, IdeaStatus.ENCOURS, Department.INFORMATIQUE, student(10L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", Department.INFORMATIQUE));
        Comment firstComment = comment(1L, "Amelioration du suivi des absences", LocalDate.of(2026, 4, 1), author, idea);
        Comment secondComment = comment(2L, "Reservation des salles prioritaire", LocalDate.of(2026, 4, 2), author, idea);

        when(ideaRepository.findById(1L)).thenReturn(Optional.of(idea));
        when(commentRepository.findByIdeaId(1L)).thenReturn(List.of(firstComment, secondComment));

        List<CommentSummaryDto> result = commentService.getCommentsByIdea(1L);

        assertEquals(List.of(
            new CommentSummaryDto("Amelioration du suivi des absences", LocalDate.of(2026, 4, 1), "Sarra Ben Salah"),
            new CommentSummaryDto("Reservation des salles prioritaire", LocalDate.of(2026, 4, 2), "Sarra Ben Salah")
        ), result);
    }

    @Test
    void deleteCommentShouldAllowOwnerStudent() {
        Etudiant owner = student(10L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", Department.INFORMATIQUE);
        Comment comment = comment(1L, "Amelioration du suivi des absences", LocalDate.of(2026, 4, 1), owner, idea(1L, "Gestion des salles de cours", CategoryIdea.SERVICES, IdeaStatus.ENCOURS, Department.INFORMATIQUE, owner));

        setCurrentUser(owner);
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));

        commentService.deleteComment(1L);

        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteCommentShouldAllowAdmin() {
        Admin admin = admin(99L, "Nadia Ben Ali", "nadia.benali@enicar.ucar.tn", Department.INFORMATIQUE);
        Etudiant author = student(20L, "Sarra Ben Salah", "sarra.bensalah@enicar.ucar.tn", Department.ELECTRIQUE);
        Comment comment = comment(1L, "Amelioration du suivi des absences", LocalDate.of(2026, 4, 1), author, idea(1L, "Gestion des salles de cours", CategoryIdea.SERVICES, IdeaStatus.ENCOURS, Department.INFORMATIQUE, author));

        setCurrentUser(admin);
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));

        commentService.deleteComment(1L);

        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteCommentShouldRejectAnotherStudent() {
        Etudiant owner = student(10L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", Department.INFORMATIQUE);
        Etudiant otherStudent = student(11L, "Sarra Ben Salah", "sarra.bensalah@enicar.ucar.tn", Department.ELECTRIQUE);
        Comment comment = comment(1L, "Amelioration du suivi des absences", LocalDate.of(2026, 4, 1), owner, idea(1L, "Gestion des salles de cours", CategoryIdea.SERVICES, IdeaStatus.ENCOURS, Department.INFORMATIQUE, owner));

        setCurrentUser(otherStudent);
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));

        assertThrows(AccessDeniedException.class, () -> commentService.deleteComment(1L));
        verify(commentRepository, never()).delete(any());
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

    private Admin admin(Long id, String name, String email, Department department) {
        return Admin.builder()
                .id(id)
                .name(name)
                .email(email)
                .password("encoded")
                .phoneNumber("91234567")
                .department(department)
                .role(Role.ADMIN)
                .build();
    }

    private Idea idea(Long id, String title, CategoryIdea category, IdeaStatus status, Department department, Etudiant student) {
        Idea idea = new Idea();
        idea.setId(id);
        idea.setTitle(title);
        idea.setDescription("Description de l idee");
        idea.setCategory(category);
        idea.setStatus(status);
        idea.setDepartment(department);
        idea.setEtudiant(student);
        return idea;
    }

    private Comment comment(Long id, String content, LocalDate createdAt, Etudiant student, Idea idea) {
        Comment comment = new Comment();
        comment.setId(id);
        comment.setContent(content);
        comment.setCreatedAt(createdAt);
        comment.setEtudiant(student);
        comment.setIdea(idea);
        return comment;
    }
}