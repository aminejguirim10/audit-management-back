package tn.enicarthage.auditmanagementback.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import tn.enicarthage.auditmanagementback.security.config.JwtService;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite de tests unitaires pour le composant cryptographique JWT.
 * Référence Plan de Test: TU-F-03
 */
class JwtServiceTest {

    private JwtService jwtService;
    // Clé secrète de test HMAC-SHA256 valide (256 bits encodés en hexadécimal/base64)
    private static final String TEST_SECRET = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private static final long TEST_ACCESS_EXPIRATION = 900000L; // 15 min
    private static final long TEST_REFRESH_EXPIRATION = 604800000L; // 7 jours

    @BeforeEach
    void setUp() throws Exception {
        jwtService = new JwtService();
        setField(jwtService, "secretKey", TEST_SECRET);
        setField(jwtService, "jwtExpiration", TEST_ACCESS_EXPIRATION);
        setField(jwtService, "refreshExpiration", TEST_REFRESH_EXPIRATION);
        setField(jwtService, "passwordResetTokenExpirationMinutes", 15L);
    }

    /**
     * =========================================================================================
     * [TU-F-03] Génération et signature des tokens JWT (Access & Refresh)
     * Module: JwtService.generateToken(UserDetails), generateRefreshToken()
     * Données: Objet UserDetails valide (email, rôle, département)
     * Pré: Clé secrète configurée (HS256, 256 bits)
     * Post: Tokens cryptographiques générés
     * Attendu: Tokens JWT signés valides ; extractUsername() renvoie fidèlement l'email ;
     *          token non expiré et vérification d'intégrité positive
     * =========================================================================================
     */
    @Test
    @DisplayName("[TU-F-03] Amine - Génération et signature des tokens JWT (Access & Refresh)")
    void tu_f_03_generateAndValidateJwtTokens() {
        String email = "auditeur.qualite@enicarthage.tn";
        UserDetails userDetails = new User(email, "hashedPassword", Collections.emptyList());

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", "AUDITEUR");
        extraClaims.put("department", "INFORMATIQUE");

        // 1. Génération Access Token
        String accessToken = jwtService.generateToken(extraClaims, userDetails);
        assertNotNull(accessToken, "L'Access Token ne doit pas être nul");
        assertFalse(accessToken.isEmpty());

        // 2. Vérification de l'extraction des données du token
        String extractedEmail = jwtService.extractUsername(accessToken);
        assertEquals(email, extractedEmail, "Le subject extrait du token doit correspondre à l'email");

        // 3. Validation de validité du token
        boolean isValid = jwtService.isTokenValid(accessToken, userDetails);
        assertTrue(isValid, "Le token doit être valide pour l'utilisateur fourni");

        // 4. Génération Refresh Token
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        assertNotNull(refreshToken, "Le Refresh Token ne doit pas être nul");
        assertEquals(email, jwtService.extractUsername(refreshToken), "Le subject du Refresh Token doit correspondre");
        assertTrue(jwtService.isTokenValid(refreshToken, userDetails), "Le refresh token doit être valide");
    }

    @Test
    @DisplayName("[TU-F-03-BIS] Amine - Rejet de token pour utilisateur différent")
    void tu_f_03_tokenShouldBeInvalidForDifferentUser() {
        UserDetails user1 = new User("amine@enicarthage.tn", "pass", Collections.emptyList());
        UserDetails user2 = new User("wiem@enicarthage.tn", "pass", Collections.emptyList());

        String token = jwtService.generateToken(user1);
        assertFalse(jwtService.isTokenValid(token, user2), "Le token ne doit pas être valide pour un autre utilisateur");
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}