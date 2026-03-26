package tn.enicarthage.auditmanagementback.service;

import tn.enicarthage.auditmanagementback.dto.TypeAudit.AddTypeAuditDto;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.UpdateTypeAuditDto;

import java.util.List;

public interface TypeAuditService {

    Object add(AddTypeAuditDto dto);

    List<?> findAll();

    Object findById(Long id);

    Object update(Long id, UpdateTypeAuditDto dto);

    void delete(Long id);
}