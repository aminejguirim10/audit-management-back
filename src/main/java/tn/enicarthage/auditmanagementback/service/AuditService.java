package tn.enicarthage.auditmanagementback.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import tn.enicarthage.auditmanagementback.dto.Audit.AddAuditDto;
import tn.enicarthage.auditmanagementback.dto.Audit.AuditDetailsDto;
import tn.enicarthage.auditmanagementback.dto.Audit.AuditSummaryDto;
import tn.enicarthage.auditmanagementback.dto.Audit.ChatAuditSummaryDto;
import tn.enicarthage.auditmanagementback.dto.Audit.UpdateAuditDto;
import tn.enicarthage.auditmanagementback.dto.Option.FindOneOptionDto;
import tn.enicarthage.auditmanagementback.dto.Question.AddQuestionDto;
import tn.enicarthage.auditmanagementback.dto.Question.FindOneQuestionDto;
import tn.enicarthage.auditmanagementback.exception.*;
import tn.enicarthage.auditmanagementback.model.*;
import tn.enicarthage.auditmanagementback.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import tn.enicarthage.auditmanagementback.security.util.SecurityUtils;


import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuditService {
    private final AuditRepository auditRepository;
    private final AuditeurRepository auditeurRepository;
    private final TypeAuditRepository typeAuditRepository;
    private final QuestionService questionService;
    private final ReponseRepository reponseRepository;
    public AuditService(AuditRepository auditRepository, AuditeRepository auditeRepository, AuditeurRepository auditeurRepository, TypeAuditRepository typeAuditRepository, QuestionService questionService, ReponseRepository reponseRepository) {
        this.auditRepository = auditRepository;
        this.auditeurRepository = auditeurRepository;
        this.typeAuditRepository = typeAuditRepository;
        this.questionService = questionService;
        this.reponseRepository = reponseRepository;
    }

    public void addAudit(AddAuditDto auditDto)  {

        Auditeur auditeur = resolveAuditeur();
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
    private Auditeur resolveAuditeur() {
        if (!SecurityUtils.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifié");
        }
        User currentUser = SecurityUtils.getCurrentUser();
        if (!(currentUser instanceof Auditeur auditeur)) {
            throw new AccessDeniedException("Seul un auditeur authentifié peut créer un audit");
        }
        return auditeurRepository.findById(auditeur.getId())
                .orElseThrow(() -> new AuditeurNotFoundException("Auditeur authentifié introuvable"));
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
                .orElseThrow(() -> new AuditNotFoundException("Audit n'existe pas"));
        updateAuditStatusIfNeeded(audit);
        auditRepository.save(audit);
        List<Reponse> responses = reponseRepository.findByQuestion_Audit_Id(id);

        Map<Long, Reponse> responseMap = responses.stream()
                .collect(Collectors.toMap(
                        r -> r.getQuestion().getId(),
                        r -> r
                ));

        List<FindOneQuestionDto> questions = audit.getQuestions()
                .stream()
                .map(q -> {

                    Reponse r = responseMap.get(q.getId());

                    return new FindOneQuestionDto(
                            q.getId(),
                            q.getTitle(),
                            q.getOptions()
                                    .stream()
                                    .map(o -> new FindOneOptionDto(
                                            o.getId(),
                                            o.getLabel(),
                                            o.getSortOrder()
                                    ))
                                    .toList(),
                            r != null ? r.getOptionChoisie().getId() : null,
                            r != null ? r.getScore() : null
                    );
                })
                .toList();

        return new AuditDetailsDto(
                audit.getTitle(),
                audit.getDepartment(),
                audit.getType().getName(),
                audit.getStatus(),
                audit.getAudite().getName(),
                audit.getAuditeur().getName(),
                audit.getScoreTotal(),
                audit.getResult(),
                questions
        );
    }
    public List<AuditSummaryDto> findAll() {

        return auditRepository.findAll()
                .stream()
                .map(audit -> {
                    updateAuditStatusIfNeeded(audit);
                    return audit;
                })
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

    public List<ChatAuditSummaryDto> getMyChatAudits() {
        if (!SecurityUtils.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifie");
        }

        User currentUser = SecurityUtils.getCurrentUser();
        if (currentUser == null) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifie");
        }

        List<Audit> audits;
        if (currentUser instanceof Auditeur) {
            audits = auditRepository.findByAuditeurIdOrderByDateDebutDesc(currentUser.getId());
        } else if (currentUser instanceof Audite) {
            audits = auditRepository.findByAuditeIdOrderByDateDebutDesc(currentUser.getId());
        } else {
            throw new AccessDeniedException("Seuls l'auditeur et l'audite peuvent acceder a la messagerie");
        }

        return audits.stream()
                .map(this::mapToChatAuditSummary)
                .toList();
    }

    public ChatAuditSummaryDto getMyChatAuditById(Long auditId) {
        if (!SecurityUtils.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifie");
        }

        User currentUser = SecurityUtils.getCurrentUser();
        if (currentUser == null) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifie");
        }

        if (!(currentUser instanceof Auditeur) && !(currentUser instanceof Audite)) {
            throw new AccessDeniedException("Seuls l'auditeur et l'audite peuvent acceder a la messagerie");
        }

        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new AuditNotFoundException("Audit n'existe pas"));

        boolean allowed = auditRepository.existsConversationParticipant(auditId, currentUser.getId());
        if (!allowed) {
            throw new AccessDeniedException("Vous n'avez pas acces a cette conversation d'audit");
        }

        return mapToChatAuditSummary(audit);
    }

    private ChatAuditSummaryDto mapToChatAuditSummary(Audit audit) {
        return new ChatAuditSummaryDto(
                audit.getId(),
                audit.getTitle(),
                audit.getStatus(),
                audit.getDepartment(),
                audit.getDateDebut(),
                audit.getDateFin(),
                audit.getType() != null ? audit.getType().getName() : null,
                audit.getAudite() != null ? audit.getAudite().getId() : null,
                audit.getAudite() != null ? audit.getAudite().getName() : null,
                audit.getAuditeur() != null ? audit.getAuditeur().getId() : null,
                audit.getAuditeur() != null ? audit.getAuditeur().getName() : null
        );
    }

    public void deleteAudit(Long auditId) {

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
    public void updateAuditStatusIfNeeded(Audit audit) {

        LocalDate today = LocalDate.now();

        if (today.isAfter(audit.getDateFin())) {
            audit.setStatus(AuditStatus.TERMINEE);
        } else if (
                (today.isEqual(audit.getDateDebut()) || today.isAfter(audit.getDateDebut()))
                        && today.isBefore(audit.getDateFin())
        ) {
            audit.setStatus(AuditStatus.EN_COURS);
        } else if (today.isBefore(audit.getDateDebut())) {
            audit.setStatus(AuditStatus.PLANIFIE);
        }
    }
    // TODO : Ajout de l'audite lors du "submit"
}


