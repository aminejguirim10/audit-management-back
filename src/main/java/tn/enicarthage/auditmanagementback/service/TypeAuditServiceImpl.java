package tn.enicarthage.auditmanagementback.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.AddTypeAuditDto;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.UpdateTypeAuditDto;
import tn.enicarthage.auditmanagementback.repository.TypeAuditRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class TypeAuditServiceImpl implements TypeAuditService {

    private final TypeAuditRepository typeAuditRepository;

    @Override
    public Object add(AddTypeAuditDto dto) {
        return null;
    }

    @Override
    public List<?> findAll() {
        return typeAuditRepository.findAll();
    }

    @Override
    public Object findById(Long id) {
        return typeAuditRepository.findById(id).orElseThrow(
                () -> new RuntimeException("TypeAudit not found with id: " + id)
        );
    }

    @Override
    public Object update(Long id, UpdateTypeAuditDto dto) {
        return null;
    }

    @Override
    public void delete(Long id) {
        typeAuditRepository.deleteById(id);
    }
}