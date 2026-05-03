package tn.enicarthage.auditmanagementback.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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

    @Test
    void registerShouldCreateEtudiantAndReturnTokens() {
        RegisterRequest request = registerRequest("ETUDIANT");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(anyMap(), any(UserDetails.class))).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any(UserDetails.class))).thenReturn("refresh-token");
        when(jwtService.getJwtExpiration()).thenReturn(7_200_000L);

        AuthenticationResponse response = authenticationService.register(request);

        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(7_200L, response.getExpiresIn());
        assertEquals(request.getEmail(), response.getEmail());
        assertEquals("ETUDIANT", response.getRole());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerShouldRejectDuplicateEmail() {
        RegisterRequest request = registerRequest("ETUDIANT");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authenticationService.register(request));
        verify(passwordEncoder, never()).encode(any());
        verify(jwtService, never()).generateToken(anyMap(), any(UserDetails.class));
    }

    @Test
    void registerAdminShouldForceAdminRole() {
        RegisterRequest request = registerRequest("ETUDIANT");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(anyMap(), any(UserDetails.class))).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any(UserDetails.class))).thenReturn("refresh-token");
        when(jwtService.getJwtExpiration()).thenReturn(7_200_000L);

        AuthenticationResponse response = authenticationService.registerAdmin(request);

        assertEquals("ADMIN", response.getRole());
        assertEquals(request.getEmail(), response.getEmail());
    }

    @Test
    void authenticateShouldReturnTokensWhenCredentialsAreValid() {
        AuthenticationRequest request = authenticationRequest();
        User user = auditeur(request.getEmail());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock(Authentication.class));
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