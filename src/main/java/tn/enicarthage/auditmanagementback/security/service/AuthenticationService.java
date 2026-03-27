package tn.enicarthage.auditmanagementback.security.service;


import lombok.RequiredArgsConstructor;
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
import tn.enicarthage.auditmanagementback.security.dto.RegisterRequest;

/*
 * Service class handling authentication operations.
 * Provides user registration, login, and token refresh functionality.
 */
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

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
            throw new IllegalArgumentException("Email already registered: " + request.getEmail());
        }

        // Build the correct entity type based on role so JOINED inheritance
        // creates both users and the matching child table row with same id.
        User user = buildUserByRole(request, role);

        userRepository.save(user);

        // Generate tokens
        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return buildAuthenticationResponse(user, accessToken, refreshToken);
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
            throw new BadCredentialsException("Invalid email or password");
        }

        // Fetch user from database
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        // Generate tokens
        String accessToken = jwtService.generateToken(user);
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
            throw new BadCredentialsException("Invalid refresh token");
        }

        // Fetch user
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        // Validate refresh token
        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }

        // Generate new access token
        String newAccessToken = jwtService.generateToken(user);

        return buildAuthenticationResponse(user, newAccessToken, refreshToken);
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

    private User buildUserByRole(RegisterRequest request, Role role) {
        Department department = Department.valueOf(request.getDepartment());
        String encodedPassword = passwordEncoder.encode(request.getPassword());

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
