package tn.enicarthage.auditmanagementback.exception;

public class TypeAuditNotFoundException extends RuntimeException {
    public TypeAuditNotFoundException(Long id) {
        super("TypeAudit not found with id: " + id);
    }
}