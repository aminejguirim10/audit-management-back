package tn.enicarthage.auditmanagementback.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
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
import tn.enicarthage.auditmanagementback.security.service.email.TemplateEmailService;
import tn.enicarthage.auditmanagementback.security.service.email.EmailTemplate;
import lombok.extern.slf4j.Slf4j;


import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
public class AuditService {
    private final AuditRepository auditRepository;
    private final AuditeRepository auditeRepository;
    private final AuditeurRepository auditeurRepository;
    private final TypeAuditRepository typeAuditRepository;
    private final QuestionService questionService;
    private final ReponseRepository reponseRepository;
    private final TemplateEmailService templateEmailService;

    public AuditService(AuditRepository auditRepository, AuditeRepository auditeRepository, AuditeurRepository auditeurRepository, TypeAuditRepository typeAuditRepository, QuestionService questionService, ReponseRepository reponseRepository, TemplateEmailService templateEmailService) {
        this.auditRepository = auditRepository;
        this.auditeRepository = auditeRepository;
        this.auditeurRepository = auditeurRepository;
        this.typeAuditRepository = typeAuditRepository;
        this.questionService = questionService;
        this.reponseRepository = reponseRepository;
        this.templateEmailService = templateEmailService;
    }

    public void addAudit(AddAuditDto auditDto)  {

        User user = SecurityUtils.getCurrentUser();
        if (user == null) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifié");
        }
        if (!(user instanceof Auditeur)) {
            throw new AccessDeniedException("Seul un auditeur authentifié peut créer un audit");
        }
        Auditeur auditeur = (Auditeur) user;
        Audite audite = auditeRepository.findById(auditDto.auditeId())
                .orElseThrow(() -> new AuditeNotFoundException("Audite n'existe pas"));
        TypeAudit typeAudit = typeAuditRepository.findById(auditDto.typeAuditId())
                .orElseThrow(() -> new TypeAuditNotFoundException(auditDto.typeAuditId()));
        LocalDate today = LocalDate.now();

        if (auditDto.dateDebut().isAfter(auditDto.dateFin())) {
            throw new DateException("DateDebut doit être avant dateFin");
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
            throw new DateException("L'audit est déjà terminé (dateFin dépassée)");
        }

            Audit audit = Audit.builder()
                    .title(auditDto.title())
                    .department(auditDto.department())
                    .dateDebut(auditDto.dateDebut())
                    .dateFin(auditDto.dateFin())
                    .status(status)
                    .auditeur(auditeur)
                    .audite(audite)
                    .type(typeAudit)
                    .build();

            audit = auditRepository.save(audit);

            // délégation au QuestionService
            if (auditDto.questions() != null) {
                for (AddQuestionDto qDto : auditDto.questions()) {
                    questionService.createQuestion(qDto, audit);
                }
            }

            // Envoyer l'email à l'audité
            sendAuditAssignmentEmail(audit);
    }

    @Value("${application.frontend.url}")
    private String frontendUrl;

    private void sendAuditAssignmentEmail(Audit audit) {
        try {
            Map<String, Object> variables = Map.of(
                "auditeName", audit.getAudite().getName(),
                "auditeurName", audit.getAuditeur().getName(),
                "auditTitle", audit.getTitle(),
                "auditType", audit.getType().getName(),
                "department", formatDepartmentName(audit.getDepartment()),
                "dateDebut", audit.getDateDebut().toString(),
                "dateFin", audit.getDateFin().toString(),
                "frontendUrl", frontendUrl
            );

            templateEmailService.sendHtmlEmail(
                audit.getAudite().getEmail(),
                EmailTemplate.NEW_AUDIT_ASSIGNED,
                variables,
                "Un nouvel audit vous a été assigné : " + audit.getTitle()
            );
            log.info("Email d'assignation envoyé à {}", audit.getAudite().getEmail());
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email d'assignation d'audit", e);
        }
    }

    private String formatDepartmentName(Department dept) {
        if (dept == null) return "--";
        String name = dept.name().toLowerCase().replace('_', ' ');
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    public void updateAudit(UpdateAuditDto dto) {

        Audit audit = auditRepository.findById(dto.auditId())
                .orElseThrow(() -> new AuditNotFoundException("Audit n'existe pas"));
            TypeAudit typeAudit = typeAuditRepository.findById(dto.typeAuditId())
                .orElseThrow(() -> new TypeAuditNotFoundException(dto.typeAuditId()));
        if (audit.getStatus() == AuditStatus.TERMINEE) {
            throw new DateException("Impossible de modifier un audit terminé");
        }

        if (dto.dateDebut().isAfter(dto.dateFin())) {
            throw new DateException("DateDebut doit être avant dateFin");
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
            throw new DateException("Audit déjà terminé, modification interdite");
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
        verifyAuditAccess(audit);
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
                            r != null ? r.getId() : null,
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
                audit.getDateDebut(),
                audit.getDateFin(),
                audit.getScoreTotal(),
                audit.getResult(),
                questions
        );
    }
    public List<AuditSummaryDto> findAll() {
        User currentUser = SecurityUtils.getCurrentUser();
        List<Audit> audits;

        if (currentUser == null || currentUser.getRole() == null) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifié");
        }

        switch (currentUser.getRole()) {
            case ADMIN -> audits = auditRepository.findAll();
            case AUDITEUR -> audits = auditRepository.findByAuditeurId(currentUser.getId());
            case AUDITE -> audits = auditRepository.findByAuditeId(currentUser.getId());
            default -> throw new AccessDeniedException("Accès refusé");
        }

        return audits.stream()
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
                        audit.getAuditeur().getName(),
                        audit.getDateDebut(),
                        audit.getDateFin(),
                        audit.getScoreTotal(),
                        audit.getQuestions() != null ? audit.getQuestions().size() : 0
                ))
                .toList();
    }
    private void verifyAuditAccess(Audit audit) {
        User currentUser = SecurityUtils.getCurrentUser();
        if (currentUser == null) {
            throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifié");
        }

        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }

        if (currentUser.getRole() == Role.AUDITEUR) {
            if (audit.getAuditeur() == null || !audit.getAuditeur().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("Vous ne pouvez voir que vos propres audits");
            }
            return;
        }

        if (currentUser.getRole() == Role.AUDITE) {
            if (audit.getAudite() == null || !audit.getAudite().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("Vous ne pouvez voir que vos audits dédiés");
            }
            return;
        }

        throw new AccessDeniedException("Accès refusé");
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
        verifyAuditAccess(audit);

        if (audit.getStatus() == AuditStatus.EN_COURS) {
            throw new DateException("Impossible de supprimer un audit en cours");
        }
        if (audit.getStatus() == AuditStatus.TERMINEE) {
            throw new DateException("Impossible de supprimer un audit terminé");
        }

        auditRepository.delete(audit);
    }
    public void updateAuditStatusIfNeeded(Audit audit) {
        if (audit.getStatus() == AuditStatus.TERMINEE) {
            return;
        }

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

}


