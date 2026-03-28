package tn.enicarthage.auditmanagementback.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.AddTypeAuditDto;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.FindOneTypeAuditDto;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.UpdateTypeAuditDto;
import tn.enicarthage.auditmanagementback.exception.TypeAuditAlreadyExistsException;
import tn.enicarthage.auditmanagementback.exception.TypeAuditNotFoundException;
import tn.enicarthage.auditmanagementback.model.TypeAudit;
import tn.enicarthage.auditmanagementback.repository.TypeAuditRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class TypeAuditService {

    private final TypeAuditRepository typeAuditRepository;

    // CRÉATION
    public FindOneTypeAuditDto add(AddTypeAuditDto dto) {
        if (typeAuditRepository.existsByName(dto.name())) {
            throw new TypeAuditAlreadyExistsException(dto.name());
        }
        TypeAudit typeAudit = TypeAudit.builder()
                .name(dto.name())
                .description(dto.description())
                .color(dto.color())
                .build();
        TypeAudit saved = typeAuditRepository.save(typeAudit);
        return toDto(saved);
    }

    // LISTE DE TOUS LES TYPES
    public List<FindOneTypeAuditDto> findAll() {
        return typeAuditRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    // RECHERCHE PAR ID
    public FindOneTypeAuditDto findById(Long id) {
        TypeAudit typeAudit = typeAuditRepository.findById(id)
                .orElseThrow(() -> new TypeAuditNotFoundException(id));
        return toDto(typeAudit);
    }

    // MISE À JOUR
    public FindOneTypeAuditDto update(Long id, UpdateTypeAuditDto dto) {
        TypeAudit typeAudit = typeAuditRepository.findById(id)
                .orElseThrow(() -> new TypeAuditNotFoundException(id));
        if (dto.name() != null) typeAudit.setName(dto.name());
        if (dto.description() != null) typeAudit.setDescription(dto.description());
        if (dto.color() != null) typeAudit.setColor(dto.color());
        return toDto(typeAuditRepository.save(typeAudit));
    }

    // SUPPRESSION
    public void delete(Long id) {
        if (!typeAuditRepository.existsById(id)) {
            throw new TypeAuditNotFoundException(id);
        }
        typeAuditRepository.deleteById(id);
    }

    // CONVERSION ENTITÉ → DTO
    private FindOneTypeAuditDto toDto(TypeAudit typeAudit) {
        return new FindOneTypeAuditDto(
                typeAudit.getId(),
                typeAudit.getName(),
                typeAudit.getDescription(),
                typeAudit.getColor()
        );
    }
}