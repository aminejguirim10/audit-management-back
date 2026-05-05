package tn.enicarthage.auditmanagementback.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.enicarthage.auditmanagementback.dto.Reponse.AddReponseDto;
import tn.enicarthage.auditmanagementback.dto.Reponse.UpdateReponseDto;
import tn.enicarthage.auditmanagementback.exception.AuditeNotFoundException;
import tn.enicarthage.auditmanagementback.exception.DateException;
import tn.enicarthage.auditmanagementback.exception.QuestionNotFoundException;
import tn.enicarthage.auditmanagementback.model.*;
import tn.enicarthage.auditmanagementback.repository.*;
import tn.enicarthage.auditmanagementback.security.util.SecurityUtils;

import tn.enicarthage.auditmanagementback.security.service.email.TemplateEmailService;
import tn.enicarthage.auditmanagementback.security.service.email.EmailTemplate;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;

@Service
@Transactional
@Slf4j
public class ReponseService {
    private final ReponseRepository reponseRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final AuditeRepository auditeRepository;
    private final AuditRepository auditRepository;
    private final TemplateEmailService templateEmailService;

    @Value("${application.frontend.url}")
    private String frontendUrl;

    public ReponseService(ReponseRepository reponseRepository,
                          QuestionRepository questionRepository,
                          OptionRepository optionRepository,
                          AuditeRepository auditeRepository, AuditRepository auditRepository, TemplateEmailService templateEmailService) {
        this.reponseRepository = reponseRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.auditeRepository = auditeRepository;
        this.auditRepository = auditRepository;
        this.templateEmailService = templateEmailService;
    }

    public void addReponse(AddReponseDto dto) {

        Question question = questionRepository.findById(dto.questionId())
                .orElseThrow(() -> new QuestionNotFoundException("Question n'existe pas"));

        Option option = optionRepository.findById(dto.optionId())
                .orElseThrow(() -> new RuntimeException("Option n'existe pas"));

        User user = SecurityUtils.getCurrentUser();
        if (user == null) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifié");
        }
        if (!(user instanceof Audite)) {
            throw new AccessDeniedException("Seul un audité authentifié peut ajouter une réponse");
        }
        Audite audite = (Audite) user;

        if (question.getAudit().getStatus() == AuditStatus.TERMINEE) {
            throw new DateException("L'audit est terminé !");
        }
        if (question.getAudit().getStatus() == AuditStatus.PLANIFIE) {
            throw new DateException("L'audit n'a pas encore commencé !");
        }
        if (question.getAudit().getAudite() == null || !question.getAudit().getAudite().getId().equals(audite.getId())) {
            throw new AccessDeniedException("Vous ne pouvez répondre qu'aux audits qui vous sont dédiés");
        }

        if (!option.getQuestion().getId().equals(question.getId())) {
            throw new RuntimeException("Option ne correspond pas à la question");
        }

        int totalOptions = question.getOptions().size();
        int threshold = (totalOptions / 2) + 1;

        int score = option.getSortOrder() < threshold ? 1 : 0;

        Reponse reponse = Reponse.builder()
                .question(question)
                .optionChoisie(option)
                .audite(audite)
                .score(score)
                .build();

        reponseRepository.save(reponse);
        calculateAuditScore(question.getAudit());
    }

    public void calculateAuditScore(Audit audit) {

        List<Reponse> responses = reponseRepository
                .findByQuestion_Audit_Id(audit.getId());

        int totalScore = responses.stream()
                .mapToInt(Reponse::getScore)
                .sum();

        audit.setScoreTotal(totalScore);
        if (totalScore >= responses.size() / 2.0) {
            audit.setResult(AuditResult.VALIDE);
        } else {
            audit.setResult(AuditResult.NON_VALIDE);
        }

        int totalQuestions = audit.getQuestions().size();

        long answeredQuestions = responses.stream()
                .filter(response -> response.getQuestion() != null && response.getQuestion().getId() != null)
                .map(response -> response.getQuestion().getId())
                .distinct()
                .count();

        if (answeredQuestions == totalQuestions) {
            audit.setStatus(AuditStatus.TERMINEE);
            sendAuditCompletionEmail(audit, totalQuestions);
        } else {
            audit.setStatus(AuditStatus.EN_COURS);
        }

        auditRepository.save(audit);
    }

    private void sendAuditCompletionEmail(Audit audit, int totalQuestions) {
        try {
            double percentage = totalQuestions == 0 ? 0.0 : (audit.getScoreTotal() * 100.0) / totalQuestions;
            
            Map<String, Object> variables = Map.of(
                "auditeurName", audit.getAuditeur().getName(),
                "auditeName", audit.getAudite().getName(),
                "auditTitle", audit.getTitle(),
                "auditType", audit.getType().getName(),
                "scorePercentage", String.format("%.1f", percentage),
                "auditResult", audit.getResult().name(),
                "frontendUrl", frontendUrl
            );

            templateEmailService.sendHtmlEmail(
                audit.getAuditeur().getEmail(),
                EmailTemplate.AUDIT_COMPLETED,
                variables,
                "L'audit \"" + audit.getTitle() + "\" a été complété par " + audit.getAudite().getName()
            );
            log.info("Email de complétion envoyé à l'auditeur {}", audit.getAuditeur().getEmail());
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de complétion d'audit", e);
        }
    }
    public void updateReponse(UpdateReponseDto dto) {

        Reponse reponse = reponseRepository.findById(dto.reponseId())
                .orElseThrow(() -> new RuntimeException("Reponse n'existe pas"));
        User user = SecurityUtils.getCurrentUser();
        if (user == null) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifié");
        }
        if (!(user instanceof Audite)) {
            throw new AccessDeniedException("Seul un audité authentifié peut ajouter une réponse");
        }
        Audite audite = (Audite) user;
        if (reponse.getAudite() == null || !reponse.getAudite().getId().equals(audite.getId())) {
            throw new AccessDeniedException("Vous ne pouvez modifier que vos propres réponses");
        }

        Option option = optionRepository.findById(dto.optionId())
                .orElseThrow(() -> new RuntimeException("Option n'existe pas"));

        Question question = reponse.getQuestion();

        if (question.getAudit().getStatus() == AuditStatus.TERMINEE) {
            throw new DateException("Audit terminé, modification interdite");
        }


        if (!option.getQuestion().getId().equals(question.getId())) {
            throw new RuntimeException("Option ne correspond pas à la question");
        }


        int totalOptions = question.getOptions().size();
        int threshold = (totalOptions / 2) + 1;

        int score = option.getSortOrder() < threshold ? 1 : 0;

        reponse.setOptionChoisie(option);
        reponse.setScore(score);

        reponseRepository.save(reponse);

        calculateAuditScore(question.getAudit());
    }
}
