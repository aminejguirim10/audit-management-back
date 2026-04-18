package tn.enicarthage.auditmanagementback.service;

import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.enicarthage.auditmanagementback.dto.Option.AddOptionDto;
import tn.enicarthage.auditmanagementback.dto.Option.UpdateOptionDto;
import tn.enicarthage.auditmanagementback.exception.QuestionNotFoundException;
import tn.enicarthage.auditmanagementback.model.*;
import tn.enicarthage.auditmanagementback.repository.OptionRepository;
import tn.enicarthage.auditmanagementback.repository.QuestionRepository;
import tn.enicarthage.auditmanagementback.security.util.SecurityUtils;
import org.springframework.security.access.AccessDeniedException;
@Service
@Transactional
public class OptionService {
    private final OptionRepository optionRepository;
    private final QuestionRepository questionRepository;

    public OptionService(OptionRepository optionRepository, QuestionRepository questionRepository) {
        this.optionRepository = optionRepository;
        this.questionRepository = questionRepository;
    }

    public void addOption(Long questionId, @Valid AddOptionDto dto) {

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new QuestionNotFoundException("Question n'existe pas"));
        verifyQuestionOwnership(question);
        if (question.getType() == TypeQuestion.TRUE_FALSE) {
            throw new RuntimeException("Impossible d'ajouter des options pour une question TRUE_FALSE");
        }
        if (question.getAudit().getStatus() == AuditStatus.TERMINEE) {
            throw new RuntimeException("Impossible de modifier un audit terminé");
        }



        int order = question.getOptions() != null
                ? question.getOptions().size() + 1
                : 1;

        createOption(dto.label(), order, question);
    }

    public Option createOption(String label, int order, Question question) {

        Option option = Option.builder()
                .label(label)
                .sortOrder(order)
                .question(question)
                .build();

        return optionRepository.save(option);
    }
    public void updateOption(UpdateOptionDto dto) {

        Option option = optionRepository.findById(dto.optionId())
                .orElseThrow(() -> new RuntimeException("Option n'existe pas"));
        Question question = option.getQuestion();
        verifyQuestionOwnership(question);
        if (question.getAudit().getStatus() == AuditStatus.TERMINEE) {
            throw new RuntimeException("Impossible de modifier un audit terminé");
        }

        if (option.getQuestion().getType() == TypeQuestion.TRUE_FALSE) {
            throw new RuntimeException("Modification interdite pour TRUE_FALSE");
        }

        option.setLabel(dto.label());

        optionRepository.save(option);
    }
    public void deleteOption(Long optionId) {

        Option option = optionRepository.findById(optionId)
                .orElseThrow(() -> new RuntimeException("Option n'existe pas"));

        Question question = option.getQuestion();
        verifyQuestionOwnership(question);

        if (question.getType() == TypeQuestion.TRUE_FALSE) {
            throw new RuntimeException("Impossible de supprimer une option TRUE_FALSE");
        }

        if (question.getAudit().getStatus() == AuditStatus.EN_COURS) {
            throw new RuntimeException("Impossible de modifier un audit en cours");
        }
        if (question.getAudit().getStatus() == AuditStatus.TERMINEE) {
            throw new RuntimeException("Impossible de modifier un audit terminé");
        }


        optionRepository.delete(option);
    }
    private void verifyQuestionOwnership(Question question) {
        User currentUser = SecurityUtils.getCurrentUser();
        if (currentUser == null) {
            throw new AccessDeniedException("L'utilisateur n'est pas authentifié");
        }
        if (currentUser instanceof Auditeur auditeur) {
            if (question.getAudit() == null || question.getAudit().getAuditeur() == null
                    || !question.getAudit().getAuditeur().getId().equals(auditeur.getId())) {
                throw new AccessDeniedException("Vous ne pouvez modifier que les options des audits qui vous concernent");
            }
        }
    }
}
