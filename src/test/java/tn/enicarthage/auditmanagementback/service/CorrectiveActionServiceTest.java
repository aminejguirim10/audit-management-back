package tn.enicarthage.auditmanagementback.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import tn.enicarthage.auditmanagementback.dto.CorrectiveAction.AddCorrectiveActionDto;
import tn.enicarthage.auditmanagementback.exception.AuditNotFoundException;
import tn.enicarthage.auditmanagementback.model.Audit;
import tn.enicarthage.auditmanagementback.model.CorrectiveAction;
import tn.enicarthage.auditmanagementback.repository.AuditRepository;
import tn.enicarthage.auditmanagementback.repository.AuditeRepository;
import tn.enicarthage.auditmanagementback.repository.CorrectiveActionRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Suite de tests unitaires et d'intégration pour la persistance des actions correctives.
 * Référence Plan de Test: (TI-F-05)
 */
class CorrectiveActionServiceTest {

    @Mock
    private CorrectiveActionRepository correctiveActionRepository;

    @Mock
    private AuditRepository auditRepository;

    @Mock
    private AuditeRepository auditeRepository;

    private CorrectiveActionService correctiveActionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        correctiveActionService = new CorrectiveActionService(
                correctiveActionRepository,
                auditRepository,
                auditeRepository
        );
    }

    /**
     * =========================================================================================
     * [TI-F-05] Persistance d'une action corrective issue de l'IA dans Spring Boot
     * Module: CorrectiveActionController / CorrectiveActionService (POST /corrective-actions/audits/{id})
     * Données: DTO d'action corrective généré par l'IA (titre, 7 sections description, priorité, temps estimé)
     * Pré: Audit existant en base
     * Post: Action corrective persistée et liée à l'audit
     * Attendu: Entité CorrectiveAction correctement mappée et sauvegardée avec audit rattaché
     * =========================================================================================
     */
    @Test
    @DisplayName("[TI-F-05] Amine - Persistance d'une action corrective issue de l'IA dans Spring Boot")
    void ti_f_05_addCorrectiveActionFromAiPayloadShouldPersistSuccessfully() {
        Long auditId = 42L;
        Audit mockAudit = new Audit();
        mockAudit.setId(auditId);
        mockAudit.setTitle("Audit Sécurité Informatique ENICarthage");

        AddCorrectiveActionDto dto = new AddCorrectiveActionDto(
                "Absence de procédure d'archivage des examens",
                "- Cause racine: Manque de formalisation\n- Actions: Rédiger la procédure\n- Responsables: Resp. Pédagogique",
                "HIGH",
                "COURT TERME (2 a 4 semaines)"
        );

        when(auditRepository.findById(auditId)).thenReturn(Optional.of(mockAudit));
        when(correctiveActionRepository.save(any(CorrectiveAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Exécution de l'action
        assertDoesNotThrow(() -> correctiveActionService.addCorrectiveAction(auditId, dto));

        // Vérification de la persistance avec les bonnes valeurs
        ArgumentCaptor<CorrectiveAction> captor = ArgumentCaptor.forClass(CorrectiveAction.class);
        verify(correctiveActionRepository, times(1)).save(captor.capture());

        CorrectiveAction savedAction = captor.getValue();
        assertNotNull(savedAction);
        assertEquals(dto.title(), savedAction.getTitle());
        assertEquals(dto.description(), savedAction.getDescription());
        assertEquals(dto.priority(), savedAction.getPriority());
        assertEquals(dto.tempsEstime(), savedAction.getTempsEstime());
        assertEquals(mockAudit, savedAction.getAudit(), "L'action corrective doit être rattachée au bon audit");
    }

    @Test
    @DisplayName("[TI-F-05-ERR] Amine - Rejet si l'audit cible n'existe pas")
    void ti_f_05_addCorrectiveActionShouldThrowWhenAuditNotFound() {
        Long nonExistentAuditId = 999L;
        AddCorrectiveActionDto dto = new AddCorrectiveActionDto(
                "Titre test",
                "Description test",
                "MEDIUM",
                "MOYEN TERME"
        );

        when(auditRepository.findById(nonExistentAuditId)).thenReturn(Optional.empty());

        assertThrows(AuditNotFoundException.class, () ->
                correctiveActionService.addCorrectiveAction(nonExistentAuditId, dto)
        );

        verify(correctiveActionRepository, never()).save(any(CorrectiveAction.class));
    }
}