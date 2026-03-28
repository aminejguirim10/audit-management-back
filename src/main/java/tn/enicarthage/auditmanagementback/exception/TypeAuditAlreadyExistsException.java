package tn.enicarthage.auditmanagementback.exception;

public class TypeAuditAlreadyExistsException extends RuntimeException {
    public TypeAuditAlreadyExistsException(String name) {
        super("TypeAudit already exists with name: " + name);
    }
}