package tn.enicarthage.auditmanagementback.exception;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String email) {
        super("Un utilisateur avec l'email '" + email + "' existe déjà");
    }
}