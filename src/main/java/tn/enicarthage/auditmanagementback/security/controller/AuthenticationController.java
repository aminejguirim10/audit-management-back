package tn.enicarthage.auditmanagementback.security.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Authentification", description = "Endpoints pour l'inscription, la connexion, le rafraîchissement de jeton et la réinitialisation du mot de passe")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    /*
     * Register a new user (ADMIN-only endpoint).
     */
        @Operation(summary = "Enregistrer un utilisateur", description = "Crée un nouvel utilisateur avec le rôle fourni dans la requête et renvoie les jetons JWT générés.")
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
    @Operation(summary = "Enregistrer un administrateur", description = "Crée un compte administrateur et renvoie les jetons JWT générés. Endpoint réservé à l'administration initiale.")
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
    @Operation(summary = "Se connecter", description = "Authentifie un utilisateur avec son email et son mot de passe, puis retourne un access token et un refresh token.")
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
    @Operation(summary = "Rafraîchir le token d'accès", description = "Échange un refresh token valide contre un nouvel access token, sans modifier le refresh token.")
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> refreshToken(
            @RequestHeader("X-Refresh-Token") String refreshToken
    ) {
        AuthenticationResponse response = authenticationService.refreshToken(refreshToken);
        return ResponseEntity.ok(new ApiResponse<>("Token rafraîchi avec succès", response));
    }

    @PostMapping("/forgot-password")
        @Operation(summary = "Demander une réinitialisation du mot de passe", description = "Génère un token de réinitialisation et envoie un lien sécurisé à l'adresse email de l'utilisateur.")
    public ResponseEntity<ApiResponse<Object>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        authenticationService.forgotPassword(request);
        return ResponseEntity.ok(new ApiResponse<>("Lien de réinitialisation du mot de passe envoyé avec succès", null));
    }

    @PostMapping("/reset-password")
        @Operation(summary = "Réinitialiser le mot de passe", description = "Vérifie le token de réinitialisation puis met à jour le mot de passe après validation de la confirmation.")
    public ResponseEntity<ApiResponse<Object>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        authenticationService.resetPassword(request);
        return ResponseEntity.ok(new ApiResponse<>("Mot de passe réinitialisé avec succès", null));
    }
}

