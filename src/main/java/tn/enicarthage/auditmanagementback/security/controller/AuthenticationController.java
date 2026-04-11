package tn.enicarthage.auditmanagementback.security.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.security.dto.AuthenticationRequest;
import tn.enicarthage.auditmanagementback.security.dto.AuthenticationResponse;
import tn.enicarthage.auditmanagementback.security.dto.ForgotPasswordRequest;
import tn.enicarthage.auditmanagementback.security.dto.RegisterRequest;
import tn.enicarthage.auditmanagementback.security.dto.ResetPasswordRequest;
import tn.enicarthage.auditmanagementback.security.service.AuthenticationService;

/*
 * REST Controller for authentication operations.
 * Provides endpoints for user registration, login, and token refresh.
 * All endpoints are publicly accessible (whitelisted in SecurityConfig).
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    /*
     * Register a new user (ADMIN-only endpoint).
     */
    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        AuthenticationResponse response = authenticationService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Utilisateur enregistré avec succès", response));
    }

    /*
     * Register a new admin user.
     * Note: In production, this should be protected or removed.
     */
    @PostMapping("/register-admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> registerAdmin(
            @Valid @RequestBody RegisterRequest request
    ) {
        AuthenticationResponse response = authenticationService.registerAdmin(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Administrateur enregistré avec succès", response));
    }

    /*
     * Authenticate user and return JWT tokens.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> authenticate(
            @Valid @RequestBody AuthenticationRequest request
    ) {
        AuthenticationResponse response = authenticationService.authenticate(request);
        return ResponseEntity.ok(new ApiResponse<>("Connexion réussie", response));
    }

    /*
     * Refresh access token using refresh token.
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> refreshToken(
            @RequestHeader("X-Refresh-Token") String refreshToken
    ) {
        AuthenticationResponse response = authenticationService.refreshToken(refreshToken);
        return ResponseEntity.ok(new ApiResponse<>("Token rafraîchi avec succès", response));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Object>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        authenticationService.forgotPassword(request);
        return ResponseEntity.ok(new ApiResponse<>("Lien de réinitialisation du mot de passe envoyé avec succès", null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Object>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        authenticationService.resetPassword(request);
        return ResponseEntity.ok(new ApiResponse<>("Mot de passe réinitialisé avec succès", null));
    }
}

