package tn.enicarthage.auditmanagementback.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import tn.enicarthage.auditmanagementback.dto.Audit.AddAuditDto;
import tn.enicarthage.auditmanagementback.dto.Audit.AuditDetailsDto;
import tn.enicarthage.auditmanagementback.dto.Audit.AuditSummaryDto;
import tn.enicarthage.auditmanagementback.dto.Audit.UpdateAuditDto;
import tn.enicarthage.auditmanagementback.dto.Idea.AddIdeaDto;
import tn.enicarthage.auditmanagementback.dto.Option.FindOneOptionDto;
import tn.enicarthage.auditmanagementback.dto.Question.AddQuestionDto;
import tn.enicarthage.auditmanagementback.dto.Question.FindOneQuestionDto;
import tn.enicarthage.auditmanagementback.exception.*;
import tn.enicarthage.auditmanagementback.model.*;
import tn.enicarthage.auditmanagementback.repository.AuditRepository;
import tn.enicarthage.auditmanagementback.repository.AuditeRepository;
import tn.enicarthage.auditmanagementback.repository.AuditeurRepository;
import tn.enicarthage.auditmanagementback.repository.TypeAuditRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class AuditService {
    private final AuditRepository auditRepository;
    private final AuditeRepository auditeRepository;
    private final AuditeurRepository auditeurRepository;
    private final TypeAuditRepository typeAuditRepository;
    private final QuestionService questionService;
    public AuditService(AuditRepository auditRepository, AuditeRepository auditeRepository, AuditeurRepository auditeurRepository, TypeAuditRepository typeAuditRepository, QuestionService questionService) {
        this.auditRepository = auditRepository;
        this.auditeRepository = auditeRepository;
        this.auditeurRepository = auditeurRepository;
        this.typeAuditRepository = typeAuditRepository;
        this.questionService = questionService;
    }

    public void addAudit(AddAuditDto auditDto)  {
        Audite audite = auditeRepository.findById(auditDto.auditeId())
                .orElseThrow(() -> new AuditeNotFoundException("Audite n'existe pas"));
        Auditeur auditeur = auditeurRepository.findById(auditDto.auditeurId())
                .orElseThrow(() -> new AuditeurNotFoundException("Auditeur n'existe pas"));
        TypeAudit typeAudit = typeAuditRepository.findById(auditDto.typeAuditId())
                .orElseThrow(() -> new TypeAuditNotFoundException(auditDto.typeAuditId()));
        LocalDate today = LocalDate.now();

        if (auditDto.dateDebut().isAfter(auditDto.dateFin())) {
            throw new RuntimeException("dateDebut doit être avant dateFin");
        }

        AuditStatus status;

        if (today.isBefore(auditDto.dateDebut())) {
            status = AuditStatus.PLANIFIE;
        } else if (
                (today.isEqual(auditDto.dateDebut()) || today.isAfter(auditDto.dateDebut()))
                        &&
                        (today.isEqual(auditDto.dateFin()) || today.isBefore(auditDto.dateFin()))
        ) {
            status = AuditStatus.EN_COURS;
        } else {
            throw new RuntimeException("L'audit est déjà terminé (dateFin dépassée)");
        }

            Audit audit = Audit.builder()
                    .title(auditDto.title())
                    .department(auditDto.department())
                    .dateDebut(auditDto.dateDebut())
                    .dateFin(auditDto.dateFin())
                    .status(status)
                    .audite(audite)
                    .auditeur(auditeur)
                    .type(typeAudit)
                    .build();

            audit = auditRepository.save(audit);

            // délégation au QuestionService
            if (auditDto.questions() != null) {
                for (AddQuestionDto qDto : auditDto.questions()) {
                    questionService.createQuestion(qDto, audit);
                }
            }


    }
    public void updateAudit(UpdateAuditDto dto) {

        Audit audit = auditRepository.findById(dto.auditId())
                .orElseThrow(() -> new AuditNotFoundException("Audit n'existe pas"));
            TypeAudit typeAudit = typeAuditRepository.findById(dto.typeAuditId())
                .orElseThrow(() -> new TypeAuditNotFoundException(dto.typeAuditId()));
        if (audit.getStatus() == AuditStatus.TERMINEE) {
            throw new RuntimeException("Impossible de modifier un audit terminé");
        }

        if (dto.dateDebut().isAfter(dto.dateFin())) {
            throw new RuntimeException("dateDebut doit être avant dateFin");
        }

        LocalDate today = LocalDate.now();

        AuditStatus status;

        if (today.isBefore(dto.dateDebut())) {
            status = AuditStatus.PLANIFIE;
        } else if (
                (today.isEqual(dto.dateDebut()) || today.isAfter(dto.dateDebut()))
                        &&
                        (today.isEqual(dto.dateFin()) || today.isBefore(dto.dateFin()))
        ) {
            status = AuditStatus.EN_COURS;
        } else {
            throw new RuntimeException("Audit déjà terminé, modification interdite");
        }

        audit.setTitle(dto.title());
        audit.setDepartment(dto.department());
        audit.setType(typeAudit);
        audit.setDateDebut(dto.dateDebut());
        audit.setDateFin(dto.dateFin());
        audit.setStatus(status);

        auditRepository.save(audit);
    }
    public AuditDetailsDto findById(Long id) {

        Audit audit = auditRepository.findById(id)
                .orElseThrow(() -> new AuditNotFoundException("Audit n'existe pas'"));

        List<FindOneQuestionDto> questions = audit.getQuestions()
                .stream()
                .map(q -> new FindOneQuestionDto(
                        q.getId(),
                        q.getTitle(),
                        q.getOptions()
                                .stream()
                                .map(o -> new FindOneOptionDto(o.getId(), o.getLabel(),o.getSortOrder()))
                                .toList()
                ))
                .toList();

        return new AuditDetailsDto(
                audit.getTitle(),
                audit.getDepartment(),
                audit.getType().getName(),
                audit.getStatus(),
                audit.getAudite().getName(),
                audit.getAuditeur().getName(),
                questions
        );
    }
    public List<AuditSummaryDto> findAll() {

        return auditRepository.findAll()
                .stream()
                .map(audit -> new AuditSummaryDto(
                        audit.getId(),
                        audit.getTitle(),
                        audit.getStatus(),
                        audit.getType().getName(),
                        audit.getDepartment(),
                        audit.getAudite().getName(),
                        audit.getAuditeur().getName()

                ))
                .toList();
    }
    public void deleteAudit(Long auditId) {
       //REMARQUE :
        //@OneToMany(mappedBy = "audit", cascade = CascadeType.ALL, orphanRemoval = true)
        //private List<Question> questions;
        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new RuntimeException("Audit n'existe pas'"));

        if (audit.getStatus() == AuditStatus.EN_COURS) {
            throw new RuntimeException("Impossible de supprimer un audit en cours");
        }
        if (audit.getStatus() == AuditStatus.TERMINEE) {
            throw new RuntimeException("Impossible de supprimer un audit en terminé");
        }

        auditRepository.delete(audit);
    }
}


