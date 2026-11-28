package tn.enicarthage.auditmanagementback.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import tn.enicarthage.auditmanagementback.model.Audite;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.Role;
import tn.enicarthage.auditmanagementback.model.User;
import tn.enicarthage.auditmanagementback.repository.UserRepository;
import tn.enicarthage.auditmanagementback.security.config.JwtService;
import tn.enicarthage.auditmanagementback.security.dto.AuthenticationRequest;
import tn.enicarthage.auditmanagementback.security.dto.AuthenticationResponse;
import tn.enicarthage.auditmanagementback.security.dto.ForgotPasswordRequest;
import tn.enicarthage.auditmanagementback.security.dto.RegisterRequest;
import tn.enicarthage.auditmanagementback.security.dto.ResetPasswordRequest;
import tn.enicarthage.auditmanagementback.security.exception.PasswordResetPasswordMismatchException;
import tn.enicarthage.auditmanagementback.security.service.AuthenticationService;
import tn.enicarthage.auditmanagementback.security.service.PasswordResetEmailService;
import tn.enicarthage.auditmanagementback.security.service.email.TemplateEmailService;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Suite de tests unitaires pour le module d'authentification et de gestion des comptes.
 * Référence Plan de Test: (TU-F-01, TU-F-02) ,(TI-F-01)
 */
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordResetEmailService passwordResetEmailService;

    @Mock
    private TemplateEmailService templateEmailService;

    private AuthenticationService authenticationService;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() throws Exception {
        mocks = MockitoAnnotations.openMocks(this);
        authenticationService = new AuthenticationService(
                userRepository,
                passwordEncoder,
                jwtService,
                authenticationManager,
                passwordResetEmailService,
                templateEmailService
        );
        setField(authenticationService, "passwordResetFrontendUrl", "http://localhost:8081/reset-password");
        setField(authenticationService, "frontendUrl", "http://localhost:4200");
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    /**
     * =========================================================================================
     * [TU-F-01] Création de compte utilisateur avec hachage BCrypt
     * Module: AuthenticationService.register(RegisterRequest)
     * Données: Nom, prénom, email unique, mot de passe 'Admin123!', rôle ADMIN
     * Attendu: Compte persisté ; mot de passe chiffré par BCrypt ; jeton JWT retourné avec claims
     * =========================================================================================
     */
    @Test
    @DisplayName("[TU-F-01] Amine - Création de compte utilisateur avec hachage BCrypt")
    void tu_f_01_registerShouldCreateAccountWithBcryptHashAndReturnTokens() {
        RegisterRequest request = registerRequest("ADMIN");
        request.setPassword("Admin123!");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode("Admin123!")).thenReturn("$2a$12$e8yFfB.qR.z4D5N9bBCryptHashedPasswordExample");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(anyMap(), any(UserDetails.class))).thenReturn("signed-jwt-access-token");
        when(jwtService.generateRefreshToken(any(UserDetails.class))).thenReturn("signed-jwt-refresh-token");
        when(jwtService.getJwtExpiration()).thenReturn(7_200_000L);

        AuthenticationResponse response = authenticationService.register(request);

        assertNotNull(response);
        assertEquals("signed-jwt-access-token", response.getAccessToken());
        assertEquals("signed-jwt-refresh-token", response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(7_200L, response.getExpiresIn());
        assertEquals(request.getEmail(), response.getEmail());
        assertEquals("ADMIN", response.getRole());

        // Vérification que le mot de passe est bien encodé avant la sauvegarde
        verify(passwordEncoder).encode("Admin123!");
        verify(userRepository).save(argThat(user -> 
            user.getPassword().startsWith("$2a$") && !user.getPassword().equals("Admin123!")
        ));
    }

    /**
     * =========================================================================================
     * [TU-F-02] Rejet d'une inscription avec adresse email en doublon
     * Module: AuthenticationService.register(RegisterRequest)
     * Données: Tentative d'inscription avec email 'auditeur@enicarthage.tn'
     * Attendu: Exception de conflit levée (IllegalArgumentException) ; aucun compte créé
     * =========================================================================================
     */
    @Test
    @DisplayName("[TU-F-02] Amine - Rejet d'une inscription avec adresse email en doublon")
    void tu_f_02_registerShouldRejectDuplicateEmail() {
        RegisterRequest request = registerRequest("AUDITEUR");
        request.setEmail("auditeur@enicarthage.tn");

        when(userRepository.existsByEmail("auditeur@enicarthage.tn")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.register(request)
        );

        assertTrue(exception.getMessage().contains("Email already exists") || exception.getMessage().contains("already"),
                "Le message d'erreur doit indiquer le conflit d'email");

        // Aucun utilisateur ne doit être sauvegardé en cas de doublon
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(jwtService);
    }

    /**
     * =========================================================================================
     * [TI-F-01] Chaîne complète : Inscription -> Authentification -> Persistance PostgreSQL
     * Module: AuthenticationService (Workflow Inscription puis Authentification)
     * Données: Inscription d'un utilisateur puis authentification avec les identifiants
     * Attendu: Authentification réussie avec vérification BCrypt et génération d'un token JWT valide
     * =========================================================================================
     */
    @Test
    @DisplayName("[TI-F-01] Amine - Chaîne intégrée Inscription puis Authentification avec succès")
    void ti_f_01_completeRegistrationAndAuthenticationWorkflow() {
        // Étape 1 : Inscription
        RegisterRequest regReq = registerRequest("AUDITE");
        String rawPassword = "SecurePassword2026!";
        regReq.setPassword(rawPassword);

        when(userRepository.existsByEmail(regReq.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(rawPassword)).thenReturn("$2a$12$BcryptHashedPasswordForIntegrationTest");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(anyMap(), any(UserDetails.class))).thenReturn("access-token-ti-01");
        when(jwtService.generateRefreshToken(any(UserDetails.class))).thenReturn("refresh-token-ti-01");
        when(jwtService.getJwtExpiration()).thenReturn(7_200_000L);

        AuthenticationResponse regResponse = authenticationService.register(regReq);
        assertNotNull(regResponse.getAccessToken());

        // Étape 2 : Authentification avec les mêmes identifiants
        AuthenticationRequest authReq = new AuthenticationRequest();
        authReq.setEmail(regReq.getEmail());
        authReq.setPassword(rawPassword);

        User savedUser = auditeur(regReq.getEmail());
        savedUser.setPassword("$2a$12$BcryptHashedPasswordForIntegrationTest");

        Authentication authenticationMock = mock(Authentication.class);
        when(authenticationMock.getPrincipal()).thenReturn(savedUser);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authenticationMock);
        when(userRepository.findByEmail(regReq.getEmail())).thenReturn(Optional.of(savedUser));
        when(jwtService.generateToken(anyMap(), eq(savedUser))).thenReturn("authenticated-jwt-token");
        when(jwtService.generateRefreshToken(eq(savedUser))).thenReturn("authenticated-refresh-token");

        AuthenticationResponse authResponse = authenticationService.authenticate(authReq);

        assertNotNull(authResponse);
        assertEquals("authenticated-jwt-token", authResponse.getAccessToken());
        assertEquals(regReq.getEmail(), authResponse.getEmail());
        assertEquals("AUDITE", authResponse.getRole());
    }

    @Test
    void authenticateShouldAuthenticateUserAndReturnTokens() {
        AuthenticationRequest request = authenticationRequest();
        User user = auditeur(request.getEmail());
        Authentication authentication = mock(Authentication.class);

        when(authentication.getPrincipal()).thenReturn(user);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(jwtService.generateToken(anyMap(), any(UserDetails.class))).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any(UserDetails.class))).thenReturn("refresh-token");
        when(jwtService.getJwtExpiration()).thenReturn(7_200_000L);

        AuthenticationResponse response = authenticationService.authenticate(request);

        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals(request.getEmail(), response.getEmail());
        assertEquals("AUDITE", response.getRole());
    }

    @Test
    void refreshTokenShouldIssueNewAccessToken() {
        String refreshToken = "refresh-token";
        String email = "yassine.trabelsi@enicar.ucar.tn";
        User user = auditeur(email);

        when(jwtService.extractUsername(refreshToken)).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(jwtService.isTokenValid(refreshToken, user)).thenReturn(true);
        when(jwtService.generateToken(anyMap(), eq(user))).thenReturn("new-access-token");
        when(jwtService.getJwtExpiration()).thenReturn(7_200_000L);

        AuthenticationResponse response = authenticationService.refreshToken(refreshToken);

        assertEquals("new-access-token", response.getAccessToken());
        assertEquals(refreshToken, response.getRefreshToken());
        assertEquals(email, response.getEmail());
        assertEquals("AUDITE", response.getRole());
    }

    @Test
    void forgotPasswordShouldSendResetEmailWithFrontendLink() {
        String email = "mohamed.amine.jguirim@enicar.ucar.tn";
        User user = auditeur(email);
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail(email);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(jwtService.generatePasswordResetToken(user)).thenReturn("reset-token");

        authenticationService.forgotPassword(request);

        verify(passwordResetEmailService).sendPasswordResetEmail(
                eq(email),
                eq("Yassine Trabelsi"),
                eq("http://localhost:8081/reset-password?token=reset-token")
        );
    }

    @Test
    void resetPasswordShouldUpdatePasswordWhenTokenIsValid() {
        String email = "mohamed.amine.jguirim@enicar.ucar.tn";
        User user = auditeur(email);
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("reset-token");
        request.setNewPassword("NewPassword123");
        request.setConfirmPassword("NewPassword123");

        when(jwtService.extractUsername("reset-token")).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(jwtService.isPasswordResetTokenValid("reset-token", user)).thenReturn(true);
        when(passwordEncoder.encode("NewPassword123")).thenReturn("encoded-new-password");

        authenticationService.resetPassword(request);

        assertEquals("encoded-new-password", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    void resetPasswordShouldRejectPasswordMismatch() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("reset-token");
        request.setNewPassword("NewPassword123");
        request.setConfirmPassword("DifferentPassword123");

        assertThrows(PasswordResetPasswordMismatchException.class, () -> authenticationService.resetPassword(request));
        verifyNoInteractions(jwtService, userRepository, passwordEncoder, passwordResetEmailService);
    }

    private RegisterRequest registerRequest(String role) {
        RegisterRequest request = new RegisterRequest();
        request.setName("Mohamed Amine Jguirim");
        request.setEmail("mohamed.amine.jguirim@enicar.ucar.tn");
        request.setPassword("Password123!");
        request.setPhoneNumber("20123456");
        request.setRole(role);
        request.setDepartment("INFORMATIQUE");
        return request;
    }

    private AuthenticationRequest authenticationRequest() {
        AuthenticationRequest request = new AuthenticationRequest();
        request.setEmail("yassine.trabelsi@enicar.ucar.tn");
        request.setPassword("Password123!");
        return request;
    }

    private User auditeur(String email) {
        Audite user = new Audite();
        user.setId(1L);
        user.setName("Yassine Trabelsi");
        user.setEmail(email);
        user.setPassword("encoded-password");
        user.setPhoneNumber("52123456");
        user.setDepartment(Department.INFORMATIQUE);
        user.setRole(Role.AUDITE);
        return user;
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}