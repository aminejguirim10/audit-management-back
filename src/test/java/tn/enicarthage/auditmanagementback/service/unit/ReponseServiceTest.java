package tn.enicarthage.auditmanagementback.service.unit;

// =====================================================================
// TU-F-04 : Calcul de la note globale d'audit
// TU-F-05 : Transition automatique du statut vers TERMINEE
// Responsable : Fares
// ADAPTER : package, noms des entites/setters/repositories (marques ADAPTER)
// Lancer   : mvn test -Dtest=ReponseServiceTest
// =====================================================================

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import tn.enicarthage.auditmanagementback.model.Audit;
import tn.enicarthage.auditmanagementback.model.AuditResult;
import tn.enicarthage.auditmanagementback.model.AuditStatus;
import tn.enicarthage.auditmanagementback.model.Question;
import tn.enicarthage.auditmanagementback.model.Reponse;
import tn.enicarthage.auditmanagementback.repository.AuditRepository;
import tn.enicarthage.auditmanagementback.repository.AuditeRepository;
import tn.enicarthage.auditmanagementback.repository.OptionRepository;
import tn.enicarthage.auditmanagementback.repository.QuestionRepository;
import tn.enicarthage.auditmanagementback.repository.ReponseRepository;
import tn.enicarthage.auditmanagementback.security.service.email.TemplateEmailService;
import tn.enicarthage.auditmanagementback.service.ReponseService;

@ExtendWith(MockitoExtension.class)
class ReponseServiceTest {

    @Mock AuditRepository auditRepository;
    @Mock ReponseRepository reponseRepository;
    @Mock QuestionRepository questionRepository;
    @Mock OptionRepository optionRepository;
    @Mock AuditeRepository auditeRepository;
    @Mock TemplateEmailService templateEmailService;
    @InjectMocks ReponseService reponseService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(reponseService, "frontendUrl", "http://localhost");
    }

    @Test
    @DisplayName("TU-F-04/05 - Score et statut calcules selon les reponses enregistrees")
    void calculateAuditScore_reponsesIncompletes() {
        Question q1 = new Question();
        q1.setId(11L);
        Question q2 = new Question();
        q2.setId(12L);
        Audit audit = new Audit();
        audit.setId(1L);
        audit.setQuestions(List.of(q1, q2));

        Reponse reponse = new Reponse();
        reponse.setQuestion(q1);
        reponse.setScore(1);
        when(reponseRepository.findByQuestion_Audit_Id(1L)).thenReturn(List.of(reponse));

        reponseService.calculateAuditScore(audit);

        assertEquals(1, audit.getScoreTotal());
        assertEquals(AuditResult.VALIDE, audit.getResult());
        assertEquals(AuditStatus.EN_COURS, audit.getStatus());
        verify(auditRepository).save(audit);
        verifyNoInteractions(templateEmailService);
    }
}
