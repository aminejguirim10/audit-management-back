package tn.enicarthage.auditmanagementback.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import tn.enicarthage.auditmanagementback.dto.Reponse.AddReponseDto;
import tn.enicarthage.auditmanagementback.model.Audit;
import tn.enicarthage.auditmanagementback.model.AuditResult;
import tn.enicarthage.auditmanagementback.model.AuditStatus;
import tn.enicarthage.auditmanagementback.model.Audite;
import tn.enicarthage.auditmanagementback.model.Auditeur;
import tn.enicarthage.auditmanagementback.model.Option;
import tn.enicarthage.auditmanagementback.model.Question;
import tn.enicarthage.auditmanagementback.model.Reponse;
import tn.enicarthage.auditmanagementback.model.TypeAudit;
import tn.enicarthage.auditmanagementback.repository.AuditRepository;
import tn.enicarthage.auditmanagementback.repository.AuditeRepository;
import tn.enicarthage.auditmanagementback.repository.OptionRepository;
import tn.enicarthage.auditmanagementback.repository.QuestionRepository;
import tn.enicarthage.auditmanagementback.repository.ReponseRepository;
import tn.enicarthage.auditmanagementback.security.service.email.EmailTemplate;
import tn.enicarthage.auditmanagementback.security.service.email.TemplateEmailService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReponseServiceTest {

    @Mock
    private ReponseRepository reponseRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private OptionRepository optionRepository;

    @Mock
    private AuditeRepository auditeRepository;

    @Mock
    private AuditRepository auditRepository;

    @Mock
    private TemplateEmailService templateEmailService;

    private ReponseService reponseService;
    private AutoCloseable mocks;

    private final List<Reponse> storedResponses = new ArrayList<>();
    private Audit audit;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        reponseService = new ReponseService(
                reponseRepository,
                questionRepository,
                optionRepository,
                auditeRepository,
                auditRepository,
                templateEmailService
        );
        ReflectionTestUtils.setField(reponseService, "frontendUrl", "http://localhost:3000");

        Audite currentAudite = audite(7L, "Ahmed Audite", "audite@enicar.ucar.tn");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        currentAudite,
                        "password",
                        List.of(new SimpleGrantedAuthority("ROLE_AUDITE"))
                )
        );

        audit = new Audit();
        audit.setId(42L);
        audit.setTitle("Audit Qualite");
        audit.setStatus(AuditStatus.EN_COURS);
        audit.setAudite(currentAudite);
        audit.setAuditeur(auditeur(9L, "Sana Auditeur", "auditeur@enicar.ucar.tn"));
        audit.setType(typeAudit(3L, "Type Interne"));

        Question question1 = questionWithOptions(1L, audit, 11L, 12L);
        Question question2 = questionWithOptions(2L, audit, 21L, 22L);
        audit.setQuestions(List.of(question1, question2));

        when(questionRepository.findById(1L)).thenReturn(Optional.of(question1));
        when(questionRepository.findById(2L)).thenReturn(Optional.of(question2));
        when(optionRepository.findById(11L)).thenReturn(Optional.of(question1.getOptions().get(0)));
        when(optionRepository.findById(21L)).thenReturn(Optional.of(question2.getOptions().get(0)));

        when(reponseRepository.save(any(Reponse.class))).thenAnswer(invocation -> {
            Reponse saved = invocation.getArgument(0);
            storedResponses.add(saved);
            return saved;
        });
        when(reponseRepository.findByQuestion_Audit_Id(42L)).thenAnswer(invocation -> new ArrayList<>(storedResponses));
        when(auditRepository.save(any(Audit.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @AfterEach
    void tearDown() throws Exception {
        SecurityContextHolder.clearContext();
        mocks.close();
    }

    @Test
    void addReponseShouldAccumulateScoreAndCompleteOnlyAfterAllQuestionsAreAnswered() throws Exception {
        reponseService.addReponse(new AddReponseDto(1L, 11L));

        assertEquals(AuditStatus.EN_COURS, audit.getStatus());
        assertEquals(1, audit.getScoreTotal());
        verify(templateEmailService, never()).sendHtmlEmail(anyString(), any(EmailTemplate.class), anyMap(), anyString());

        reponseService.addReponse(new AddReponseDto(2L, 21L));

        assertEquals(AuditStatus.TERMINEE, audit.getStatus());
        assertEquals(2, audit.getScoreTotal());
        assertEquals(AuditResult.VALIDE, audit.getResult());
        verify(templateEmailService, times(1)).sendHtmlEmail(
                eq("auditeur@enicar.ucar.tn"),
                eq(EmailTemplate.AUDIT_COMPLETED),
                anyMap(),
                anyString()
        );
    }

    private Question questionWithOptions(Long questionId, Audit audit, Long correctOptionId, Long wrongOptionId) {
        Question question = new Question();
        question.setId(questionId);
        question.setAudit(audit);

        Option correctOption = option(correctOptionId, "Correct", 1, question);
        Option wrongOption = option(wrongOptionId, "Wrong", 2, question);
        question.setOptions(List.of(correctOption, wrongOption));

        return question;
    }

    private Option option(Long id, String label, int sortOrder, Question question) {
        Option option = new Option();
        option.setId(id);
        option.setLabel(label);
        option.setSortOrder(sortOrder);
        option.setQuestion(question);
        return option;
    }

    private Audite audite(Long id, String name, String email) {
        Audite audite = new Audite();
        audite.setId(id);
        audite.setName(name);
        audite.setEmail(email);
        return audite;
    }

    private Auditeur auditeur(Long id, String name, String email) {
        Auditeur auditeur = new Auditeur();
        auditeur.setId(id);
        auditeur.setName(name);
        auditeur.setEmail(email);
        return auditeur;
    }

    private TypeAudit typeAudit(Long id, String name) {
        TypeAudit typeAudit = new TypeAudit();
        typeAudit.setId(id);
        typeAudit.setName(name);
        return typeAudit;
    }
}