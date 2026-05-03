package tn.enicarthage.auditmanagementback.security.service;
import tn.enicarthage.auditmanagementback.security.service.email.TemplateEmailService;
import tn.enicarthage.auditmanagementback.security.service.email.EmailTemplate;
import lombok.extern.slf4j.Slf4j;


import io.jsonwebtoken.ExpiredJwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.enicarthage.auditmanagementback.model.Admin;
import tn.enicarthage.auditmanagementback.model.Audite;
import tn.enicarthage.auditmanagementback.model.Auditeur;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.Etudiant;
import tn.enicarthage.auditmanagementback.model.Role;
import tn.enicarthage.auditmanagementback.model.User;
import tn.enicarthage.auditmanagementback.repository.UserRepository;
import tn.enicarthage.auditmanagementback.security.config.JwtService;
import tn.enicarthage.auditmanagementback.security.dto.AuthenticationRequest;
import tn.enicarthage.auditmanagementback.security.dto.AuthenticationResponse;
import tn.enicarthage.auditmanagementback.security.dto.ForgotPasswordRequest;
import tn.enicarthage.auditmanagementback.security.dto.RegisterRequest;
import tn.enicarthage.auditmanagementback.security.dto.ResetPasswordRequest;
import tn.enicarthage.auditmanagementback.security.exception.InvalidPasswordResetTokenException;
import tn.enicarthage.auditmanagementback.security.exception.PasswordResetPasswordMismatchException;
import tn.enicarthage.auditmanagementback.security.exception.PasswordResetTokenExpiredException;
import tn.enicarthage.auditmanagementback.security.exception.PasswordResetUserNotFoundException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

/*
 * Service class handling authentication operations.
 * Provides user registration, login, and token refresh functionality.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordResetEmailService passwordResetEmailService;
    private final TemplateEmailService templateEmailService;

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+";
    private static final java.security.SecureRandom random = new java.security.SecureRandom();

    @Value("${application.security.password-reset.frontend-url}")
    private String passwordResetFrontendUrl;

    /*
     * Register a new user with USER role.
     */
    @Transactional
    public AuthenticationResponse register(RegisterRequest request) {
        return registerWithRole(request, Role.valueOf(request.getRole()));
    }

    /*
     * Register a new admin user with ADMIN role.
     * This should be protected or used only for initial admin setup.
     */
    @Transactional
    public AuthenticationResponse registerAdmin(RegisterRequest request) {
        return registerWithRole(request, Role.ADMIN);
    }

    /*
     * Internal method to register a user with a specific role.
     */
    private AuthenticationResponse registerWithRole(RegisterRequest request, Role role) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email déjà enregistré : " + request.getEmail());
        }

        // Générer un mot de passe aléatoire
        String randomPassword = generateRandomPassword(12);
        
        // Build the correct entity type based on role so JOINED inheritance
        // creates both users and the matching child table row with same id.
        User user = buildUserByRole(request, role, randomPassword);

        userRepository.save(user);

        // Envoyer l'email de bienvenue avec le mot de passe
        sendWelcomeEmail(user, randomPassword);

        // Generate tokens
        String accessToken = generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return buildAuthenticationResponse(user, accessToken, refreshToken);
    }

    private String generateRandomPassword(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }

    @Value("${application.frontend.url}")
    private String frontendUrl;

    private void sendWelcomeEmail(User user, String password) {
        try {
            Map<String, Object> variables = Map.of(
                "name", user.getName(),
                "email", user.getEmail(),
                "password", password,
                "frontendUrl", frontendUrl
            );

            templateEmailService.sendHtmlEmail(
                user.getEmail(),
                EmailTemplate.WELCOME,
                variables,
                "Bienvenue sur AuditManagement. Vos identifiants : " + user.getEmail() + " / " + password
            );
            log.info("Email de bienvenue envoyé à {}", user.getEmail());
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de bienvenue", e);
        }
    }

    /*
     * Authenticate a user and return tokens.
     */
    @Transactional(readOnly = true)
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        try {
            // Authenticate using Spring Security's AuthenticationManager
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (AuthenticationException e) {
            throw new BadCredentialsException("Email ou mot de passe invalide");
        }

        // Fetch user from database
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Utilisateur non trouvé"));

        // Generate tokens
        String accessToken = generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return buildAuthenticationResponse(user, accessToken, refreshToken);
    }

    /*
     * Refresh the access token using a valid refresh token.
     */
    @Transactional(readOnly = true)
    public AuthenticationResponse refreshToken(String refreshToken) {
        // Extract username from refresh token
        String userEmail = jwtService.extractUsername(refreshToken);

        if (userEmail == null) {
            throw new BadCredentialsException("Token de rafraîchissement invalide");
        }

        // Fetch user
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new BadCredentialsException("Utilisateur non trouvé"));

        // Validate refresh token
        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw new BadCredentialsException("Token de rafraîchissement invalide ou expiré");
        }

        // Generate new access token
        String newAccessToken = generateAccessToken(user);

        return buildAuthenticationResponse(user, newAccessToken, refreshToken);
    }

    private String generateAccessToken(User user) {
        Map<String, Object> claims = Map.of("role", user.getRole().name());
        return jwtService.generateToken(claims, user);
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail() == null ? null : request.getEmail().trim();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new PasswordResetUserNotFoundException("Aucun utilisateur trouvé avec l'email : " + email));

        String tokenValue = jwtService.generatePasswordResetToken(user);

        String resetLink = buildResetLink(tokenValue);
        passwordResetEmailService.sendPasswordResetEmail(user.getEmail(), user.getName(), resetLink);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!Objects.equals(request.getNewPassword(), request.getConfirmPassword())) {
            throw new PasswordResetPasswordMismatchException("Le nouveau mot de passe et la confirmation ne correspondent pas");
        }

        User user = validatePasswordResetTokenAndGetUser(request.getToken());
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    /*
     * Build the authentication response DTO.
     */
    private AuthenticationResponse buildAuthenticationResponse(
            User user,
            String accessToken,
            String refreshToken
    ) {
        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getJwtExpiration() / 1000) // Convert to seconds
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    private User validatePasswordResetTokenAndGetUser(String token) {
        String tokenValue = token == null ? null : token.trim();

        if (tokenValue == null || tokenValue.isBlank()) {
            throw new InvalidPasswordResetTokenException("Token de réinitialisation de mot de passe invalide");
        }

        final String email;
        try {
            email = jwtService.extractUsername(tokenValue);
        } catch (ExpiredJwtException ex) {
            throw new PasswordResetTokenExpiredException("Le token de réinitialisation de mot de passe a expiré");
        } catch (Exception ex) {
            throw new InvalidPasswordResetTokenException("Token de réinitialisation de mot de passe invalide");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new PasswordResetUserNotFoundException("Aucun utilisateur trouvé avec l'email : " + email));

        try {
            if (!jwtService.isPasswordResetTokenValid(tokenValue, user)) {
                throw new InvalidPasswordResetTokenException("Token de réinitialisation de mot de passe invalide");
            }
        } catch (ExpiredJwtException ex) {
            throw new PasswordResetTokenExpiredException("Le token de réinitialisation de mot de passe a expiré");
        } catch (InvalidPasswordResetTokenException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new InvalidPasswordResetTokenException("Token de réinitialisation de mot de passe invalide");
        }

        return user;
    }

    private String buildResetLink(String token) {
        String separator = passwordResetFrontendUrl.contains("?") ? "&" : "?";
        String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8);
        return passwordResetFrontendUrl + separator + "token=" + encodedToken;
    }

    private User buildUserByRole(RegisterRequest request, Role role, String password) {
        Department department = Department.valueOf(request.getDepartment());
        String encodedPassword = passwordEncoder.encode(password);

        return switch (role) {
            case ADMIN -> Admin.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .password(encodedPassword)
                    .role(Role.ADMIN)
                    .phoneNumber(request.getPhoneNumber())
                    .department(department)
                    .build();
            case AUDITEUR -> Auditeur.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .password(encodedPassword)
                    .role(Role.AUDITEUR)
                    .phoneNumber(request.getPhoneNumber())
                    .department(department)
                    .build();
            case AUDITE -> Audite.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .password(encodedPassword)
                    .role(Role.AUDITE)
                    .phoneNumber(request.getPhoneNumber())
                    .department(department)
                    .build();
            case ETUDIANT -> Etudiant.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .password(encodedPassword)
                    .role(Role.ETUDIANT)
                    .phoneNumber(request.getPhoneNumber())
                    .department(department)
                    .build();
        };
    }


}
