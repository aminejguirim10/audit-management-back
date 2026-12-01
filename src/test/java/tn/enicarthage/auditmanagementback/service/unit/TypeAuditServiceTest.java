package tn.enicarthage.auditmanagementback.service.unit;

// TU-F-10 : Creation d'un type d'audit (nom + couleur hexadecimale). Responsable : Wiem
// ADAPTER : TypeAudit / TypeAuditDto / TypeAuditRepository

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.enicarthage.auditmanagementback.dto.TypeAudit.AddTypeAuditDto;
import tn.enicarthage.auditmanagementback.model.TypeAudit;
import tn.enicarthage.auditmanagementback.repository.TypeAuditRepository;
import tn.enicarthage.auditmanagementback.service.TypeAuditService;

@ExtendWith(MockitoExtension.class)
class TypeAuditServiceTest {

    @Mock TypeAuditRepository typeAuditRepository;
    @InjectMocks TypeAuditService typeAuditService;

    @Test
    @DisplayName("TU-F-10 - Type d'audit enregistre avec nom et couleur fideles")
    void add_typeAuditValide() {
        AddTypeAuditDto dto = new AddTypeAuditDto(
                "Audit CTI Standard", "Accreditation CTI", "#1F4E79");

        when(typeAuditRepository.save(any(TypeAudit.class))).thenAnswer(inv -> {
            TypeAudit t = inv.getArgument(0);
            t.setId(1L); // simule l'identifiant auto-genere
            return t;
        });

        var result = typeAuditService.add(dto);

        ArgumentCaptor<TypeAudit> captor = ArgumentCaptor.forClass(TypeAudit.class);
        verify(typeAuditRepository).save(captor.capture());
        TypeAudit saved = captor.getValue();
        assertEquals("Audit CTI Standard", saved.getName());
        assertEquals("#1F4E79", saved.getColor());
        assertNotNull(saved.getId());
        assertEquals("Audit CTI Standard", result.name());
        assertEquals("#1F4E79", result.color());
    }
}
