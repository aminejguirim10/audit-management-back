package tn.enicarthage.auditmanagementback.security.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/*
 * Global exception handler for security-related exceptions.
 * Provides consistent error responses for authentication and authorization failures.
 */
@RestControllerAdvice
public class SecurityExceptionHandler {

    /*
     * Handle bad credentials exception (invalid login).
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<tn.enicarthage.auditmanagementback.dto.ApiResponse<Map<String, Object>>> handleBadCredentialsException(
            BadCredentialsException ex
    ) {
        Map<String, Object> errorDetails = buildErrorDetails(
                "INVALID_CREDENTIALS",
                ex.getMessage(),
                HttpStatus.UNAUTHORIZED.value()
        );

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse<>("Authentication failed", errorDetails));
    }

    /*
     * Handle generic authentication exceptions.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Map<String, Object>>> handleAuthenticationException(
            AuthenticationException ex
    ) {
        Map<String, Object> errorDetails = buildErrorDetails(
                "AUTHENTICATION_FAILED",
                "Authentication failed: " + ex.getMessage(),
                HttpStatus.UNAUTHORIZED.value()
        );

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse<>("Authentication failed", errorDetails));
    }

    /*
     * Handle access denied exception (insufficient permissions).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Map<String, Object>>> handleAccessDeniedException(
            AccessDeniedException ex
    ) {
        Map<String, Object> errorDetails = buildErrorDetails(
                "ACCESS_DENIED",
                "You don't have permission to access this resource",
                HttpStatus.FORBIDDEN.value()
        );

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(new ApiResponse<>("Access denied", errorDetails));
    }

    /*
     * Handle expired JWT token.
     */
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ApiResponse<Map<String, Object>>> handleExpiredJwtException(
            ExpiredJwtException ex
    ) {
        Map<String, Object> errorDetails = buildErrorDetails(
                "TOKEN_EXPIRED",
                "Your session has expired. Please login again.",
                HttpStatus.UNAUTHORIZED.value()
        );

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse<>("Token expired", errorDetails));
    }

    /*
     * Handle malformed JWT token.
     */
    @ExceptionHandler(MalformedJwtException.class)
    public ResponseEntity<ApiResponse<Map<String, Object>>> handleMalformedJwtException(
            MalformedJwtException ex
    ) {
        Map<String, Object> errorDetails = buildErrorDetails(
                "INVALID_TOKEN",
                "Invalid token format",
                HttpStatus.UNAUTHORIZED.value()
        );

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse<>("Invalid token", errorDetails));
    }

    /*
     * Handle invalid JWT signature.
     */
    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<ApiResponse<Map<String, Object>>> handleSignatureException(
            SignatureException ex
    ) {
        Map<String, Object> errorDetails = buildErrorDetails(
                "INVALID_SIGNATURE",
                "Invalid token signature",
                HttpStatus.UNAUTHORIZED.value()
        );

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse<>("Invalid token", errorDetails));
    }

    /*
     * Handle IllegalArgumentException (e.g., duplicate email).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Map<String, Object>>> handleIllegalArgumentException(
            IllegalArgumentException ex
    ) {
        Map<String, Object> errorDetails = buildErrorDetails(
                "BAD_REQUEST",
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>("Bad request", errorDetails));
    }

    @ExceptionHandler(PasswordResetUserNotFoundException.class)
    public ResponseEntity<ApiResponse<Map<String, Object>>> handlePasswordResetUserNotFoundException(
            PasswordResetUserNotFoundException ex
    ) {
        Map<String, Object> errorDetails = buildErrorDetails(
                "PASSWORD_RESET_USER_NOT_FOUND",
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse<>("Password reset failed", errorDetails));
    }

    @ExceptionHandler(InvalidPasswordResetTokenException.class)
    public ResponseEntity<ApiResponse<Map<String, Object>>> handleInvalidPasswordResetTokenException(
            InvalidPasswordResetTokenException ex
    ) {
        Map<String, Object> errorDetails = buildErrorDetails(
                "INVALID_PASSWORD_RESET_TOKEN",
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>("Password reset failed", errorDetails));
    }

    @ExceptionHandler(PasswordResetTokenExpiredException.class)
    public ResponseEntity<ApiResponse<Map<String, Object>>> handlePasswordResetTokenExpiredException(
            PasswordResetTokenExpiredException ex
    ) {
        Map<String, Object> errorDetails = buildErrorDetails(
                "PASSWORD_RESET_TOKEN_EXPIRED",
                ex.getMessage(),
                HttpStatus.GONE.value()
        );

        return ResponseEntity
                .status(HttpStatus.GONE)
                .body(new ApiResponse<>("Password reset failed", errorDetails));
    }

    @ExceptionHandler(PasswordResetPasswordMismatchException.class)
    public ResponseEntity<ApiResponse<Map<String, Object>>> handlePasswordResetPasswordMismatchException(
            PasswordResetPasswordMismatchException ex
    ) {
        Map<String, Object> errorDetails = buildErrorDetails(
                "PASSWORD_MISMATCH",
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>("Password reset failed", errorDetails));
    }

    @ExceptionHandler(PasswordResetEmailSendException.class)
    public ResponseEntity<ApiResponse<Map<String, Object>>> handlePasswordResetEmailSendException(
            PasswordResetEmailSendException ex
    ) {
        Map<String, Object> errorDetails = buildErrorDetails(
                "PASSWORD_RESET_EMAIL_SEND_FAILED",
                ex.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>("Password reset failed", errorDetails));
    }

    /*
     * Build standardized error details map.
     */
    private Map<String, Object> buildErrorDetails(String code, String message, int status) {
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("code", code);
        errorDetails.put("message", message);
        errorDetails.put("status", status);
        errorDetails.put("timestamp", LocalDateTime.now());
        return errorDetails;
    }

}

