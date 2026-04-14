package tn.enicarthage.auditmanagementback.service;

import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.enicarthage.auditmanagementback.dto.Option.AddOptionDto;
import tn.enicarthage.auditmanagementback.dto.Question.AddQuestionDto;
import tn.enicarthage.auditmanagementback.dto.Question.UpdateQuestionDto;
import tn.enicarthage.auditmanagementback.exception.AuditNotFoundException;
import tn.enicarthage.auditmanagementback.exception.OptionNotNullException;
import tn.enicarthage.auditmanagementback.exception.QuestionNotFoundException;
import tn.enicarthage.auditmanagementback.model.Audit;
import tn.enicarthage.auditmanagementback.model.AuditStatus;
import tn.enicarthage.auditmanagementback.model.Question;
import tn.enicarthage.auditmanagementback.model.TypeQuestion;
import tn.enicarthage.auditmanagementback.repository.AuditRepository;
import tn.enicarthage.auditmanagementback.repository.OptionRepository;
import tn.enicarthage.auditmanagementback.repository.QuestionRepository;

@Service
@Transactional
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final AuditRepository auditRepository;
    private final OptionService optionService;
    private final OptionRepository optionRepository;

    public QuestionService(QuestionRepository questionRepository, AuditRepository auditRepository, OptionService optionService, OptionRepository optionRepository) {
        this.questionRepository = questionRepository;
        this.auditRepository = auditRepository;
        this.optionService = optionService;
        this.optionRepository = optionRepository;
    }

    public void addQuestion(Long auditId, @Valid AddQuestionDto dto) {


        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new AuditNotFoundException("Audit n'existe pas"));
        if (audit.getStatus() == AuditStatus.TERMINEE) {
            throw new RuntimeException("Impossible de modifier un audit terminé");
        }
        createQuestion(dto, audit);
    }

    public Question createQuestion(AddQuestionDto dto, Audit audit) {

        Question question = Question.builder()
                .title(dto.title())
                .type(dto.type())
                .audit(audit)
                .build();

        question = questionRepository.save(question);
        if (dto.type() == TypeQuestion.TRUE_FALSE) {

            optionService.createOption("Oui", 1, question);
            optionService.createOption("Non", 2, question);

        }
        else if  (dto.options() == null || dto.options().isEmpty()) { throw new OptionNotNullException("Les options sont obligatoires pour une question RADIO");
        }
        else {
            int order = 1;

            for (AddOptionDto oDto : dto.options()) {
                optionService.createOption(oDto.label(), order++, question);
            }
        }
        return question;
    }
    public void updateQuestion(UpdateQuestionDto dto) {

        Question question = questionRepository.findById(dto.questionId())
                .orElseThrow(() -> new QuestionNotFoundException("Question n'existe pas"));
        if (question.getAudit().getStatus() == AuditStatus.TERMINEE) {
            throw new RuntimeException("Impossible de modifier un audit terminé");
        }

        question.setTitle(dto.title());

        if (question.getType() != dto.type()) {
            question.setType(dto.type());
            if (dto.type() == TypeQuestion.TRUE_FALSE) {
                // supprimer anciennes options
                optionRepository.deleteAll(question.getOptions());
                optionService.createOption("Oui", 1, question);
                optionService.createOption("Non", 2, question);
            }
        }

        questionRepository.save(question);
    }
    public void deleteQuestion(Long questionId) {
        //REMARQUE
        //@OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
        //private List<Option> options;
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        if (question.getAudit().getStatus() == AuditStatus.EN_COURS) {
            throw new RuntimeException("Impossible de supprimer une question d'un audit en cours");
        }
        if (question.getAudit().getStatus() == AuditStatus.TERMINEE) {
            throw new RuntimeException("Impossible de supprimer une question d'un audit terminé");
        }

        questionRepository.delete(question);
    }
}
