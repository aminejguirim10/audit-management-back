package tn.enicarthage.auditmanagementback.service;

import org.springframework.stereotype.Service;
import tn.enicarthage.auditmanagementback.repository.TypeAuditRepository;

@Service
public class TypeAuditService {
    public final TypeAuditRepository typeAuditRepository;
    public TypeAuditService(TypeAuditRepository typeAuditRepository) {
        this.typeAuditRepository = typeAuditRepository;
    }
}
