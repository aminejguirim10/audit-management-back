package tn.enicarthage.auditmanagementback.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.AddTypeAuditDto;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.FindOneTypeAuditDto;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.UpdateTypeAuditDto;
import tn.enicarthage.auditmanagementback.exception.TypeAuditAlreadyExistsException;
import tn.enicarthage.auditmanagementback.exception.TypeAuditNotFoundException;
import tn.enicarthage.auditmanagementback.model.TypeAudit;
import tn.enicarthage.auditmanagementback.repository.TypeAuditRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TypeAuditServiceTest {

    @Mock
    private TypeAuditRepository typeAuditRepository;

    private TypeAuditService typeAuditService;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        typeAuditService = new TypeAuditService(typeAuditRepository);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void addShouldPersistNewTypeAuditAndReturnDto() {
        AddTypeAuditDto dto = new AddTypeAuditDto("Audit Scolarite", "Audit du service de scolarite", "#FF5733");

        when(typeAuditRepository.existsByName("Audit Scolarite")).thenReturn(false);
        when(typeAuditRepository.save(any(TypeAudit.class))).thenAnswer(invocation -> {
            TypeAudit saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        FindOneTypeAuditDto result = typeAuditService.add(dto);

        assertEquals(new FindOneTypeAuditDto(1L, "Audit Scolarite", "Audit du service de scolarite", "#FF5733"), result);

        ArgumentCaptor<TypeAudit> captor = ArgumentCaptor.forClass(TypeAudit.class);
        verify(typeAuditRepository).save(captor.capture());
        TypeAudit saved = captor.getValue();
        assertEquals("Audit Scolarite", saved.getName());
        assertEquals("Audit du service de scolarite", saved.getDescription());
        assertEquals("#FF5733", saved.getColor());
    }

    @Test
    void addShouldRejectDuplicateTypeAuditName() {
        AddTypeAuditDto dto = new AddTypeAuditDto("Audit Scolarite", "Audit du service de scolarite", "#FF5733");

        when(typeAuditRepository.existsByName("Audit Scolarite")).thenReturn(true);

        assertThrows(TypeAuditAlreadyExistsException.class, () -> typeAuditService.add(dto));
        verify(typeAuditRepository, never()).save(any());
    }

    @Test
    void findAllShouldMapAllTypeAudits() {
        when(typeAuditRepository.findAll()).thenReturn(List.of(
            typeAudit(1L, "Audit Scolarite", "Audit du service de scolarite", "#FF5733"),
            typeAudit(2L, "Audit Bibliotheque", "Audit des ressources documentaires", "#112233")
        ));

        List<FindOneTypeAuditDto> result = typeAuditService.findAll();

        assertEquals(List.of(
                new FindOneTypeAuditDto(1L, "Audit Scolarite", "Audit du service de scolarite", "#FF5733"),
                new FindOneTypeAuditDto(2L, "Audit Bibliotheque", "Audit des ressources documentaires", "#112233")
        ), result);
    }

    @Test
    void findByIdShouldReturnMappedDto() {
        when(typeAuditRepository.findById(1L)).thenReturn(Optional.of(
            typeAudit(1L, "Audit Scolarite", "Audit du service de scolarite", "#FF5733")
        ));

        FindOneTypeAuditDto result = typeAuditService.findById(1L);

        assertEquals(new FindOneTypeAuditDto(1L, "Audit Scolarite", "Audit du service de scolarite", "#FF5733"), result);
    }

    @Test
    void updateShouldModifyOnlyProvidedFields() {
        TypeAudit existing = typeAudit(1L, "Audit Scolarite", "Audit du service de scolarite", "#111111");
        UpdateTypeAuditDto dto = new UpdateTypeAuditDto("Audit Scolarite 2026", null, "#222222");

        when(typeAuditRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(typeAuditRepository.save(any(TypeAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FindOneTypeAuditDto result = typeAuditService.update(1L, dto);

        assertEquals(new FindOneTypeAuditDto(1L, "Audit Scolarite 2026", "Audit du service de scolarite", "#222222"), result);
        assertEquals("Audit Scolarite 2026", existing.getName());
        assertEquals("Audit du service de scolarite", existing.getDescription());
        assertEquals("#222222", existing.getColor());
    }

    @Test
    void deleteShouldRemoveExistingTypeAudit() {
        when(typeAuditRepository.existsById(1L)).thenReturn(true);

        typeAuditService.delete(1L);

        verify(typeAuditRepository).deleteById(1L);
    }

    @Test
    void deleteShouldRejectMissingTypeAudit() {
        when(typeAuditRepository.existsById(1L)).thenReturn(false);

        assertThrows(TypeAuditNotFoundException.class, () -> typeAuditService.delete(1L));
        verify(typeAuditRepository, never()).deleteById(1L);
    }

    private TypeAudit typeAudit(Long id, String name, String description, String color) {
        TypeAudit typeAudit = new TypeAudit();
        typeAudit.setId(id);
        typeAudit.setName(name);
        typeAudit.setDescription(description);
        typeAudit.setColor(color);
        return typeAudit;
    }
}