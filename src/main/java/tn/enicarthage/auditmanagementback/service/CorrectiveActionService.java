package tn.enicarthage.auditmanagementback.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.enicarthage.auditmanagementback.dto.CorrectiveAction.AddCorrectiveActionDto;
import tn.enicarthage.auditmanagementback.dto.CorrectiveAction.AuditCorrectiveActionsDto;
import tn.enicarthage.auditmanagementback.dto.CorrectiveAction.CorrectiveActionItemDto;
import tn.enicarthage.auditmanagementback.exception.AuditNotFoundException;
import tn.enicarthage.auditmanagementback.exception.AuditeNotFoundException;
import tn.enicarthage.auditmanagementback.model.Audit;
import tn.enicarthage.auditmanagementback.model.Audite;
import tn.enicarthage.auditmanagementback.model.CorrectiveAction;
import tn.enicarthage.auditmanagementback.repository.AuditRepository;
import tn.enicarthage.auditmanagementback.repository.AuditeRepository;
import tn.enicarthage.auditmanagementback.repository.CorrectiveActionRepository;
import tn.enicarthage.auditmanagementback.model.User;
import tn.enicarthage.auditmanagementback.security.util.SecurityUtils;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CorrectiveActionService {
    private final CorrectiveActionRepository correctiveActionRepository;
    private final AuditRepository auditRepository;
        private final AuditeRepository auditeRepository;

        public CorrectiveActionService(CorrectiveActionRepository correctiveActionRepository,
                                                                   AuditRepository auditRepository,
                                                                   AuditeRepository auditeRepository) {
        this.correctiveActionRepository = correctiveActionRepository;
        this.auditRepository = auditRepository;
                this.auditeRepository = auditeRepository;
    }

        @Transactional
    public void addCorrectiveAction(Long auditId, AddCorrectiveActionDto correctiveActionDto) {

        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new AuditNotFoundException("Audit n'existe pas"));

        CorrectiveAction correctiveAction = CorrectiveAction.builder()
                .title(correctiveActionDto.title())
                .description(correctiveActionDto.description())
                .priority(correctiveActionDto.priority())
                .tempsEstime(correctiveActionDto.tempsEstime())
                .audit(audit)
                .build();

        correctiveActionRepository.save(correctiveAction);
    }

    public List<AuditCorrectiveActionsDto> getCorrectiveActionsForCurrentAudite() {
        Audite audite = resolveAudite();

        return auditRepository.findByAuditeIdOrderByDateDebutDesc(audite.getId())
                .stream()
                .map(audit -> new AuditCorrectiveActionsDto(
                        audit.getId(),
                        audit.getTitle(),
                        audit.getDateDebut(),
                        audit.getDateFin(),
                        audit.getAuditeur() != null ? audit.getAuditeur().getName() : null,
                        audit.getType() != null ? audit.getType().getName() : null,
                        correctiveActionRepository.findByAuditIdOrderByIdAsc(audit.getId())
                                .stream()
                                .map(this::mapToItemDto)
                                .toList()
                ))
                .toList();
    }

    

        private CorrectiveActionItemDto mapToItemDto(CorrectiveAction correctiveAction) {
                return new CorrectiveActionItemDto(
                                correctiveAction.getId(),
                                correctiveAction.getTitle(),
                                correctiveAction.getDescription(),
                                correctiveAction.getTempsEstime(),
                                correctiveAction.getPriority()
                );
        }

        private Audite resolveAudite() {
                if (!SecurityUtils.isAuthenticated()) {
                        throw new AuthenticationCredentialsNotFoundException("L'utilisateur n'est pas authentifié");
                }

                User currentUser = SecurityUtils.getCurrentUser();
                if (!(currentUser instanceof Audite audite)) {
                        throw new AccessDeniedException("Seul un audité authentifié peut consulter ses actions correctives");
                }

                return auditeRepository.findById(audite.getId())
                                .orElseThrow(() -> new AuditeNotFoundException("Audité authentifié introuvable"));
        }

}
