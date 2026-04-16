package tn.enicarthage.auditmanagementback.exception;

public class UnauthorizedAuditAccessException extends RuntimeException {
    public UnauthorizedAuditAccessException(String message) {
        super(message);
    }
}