package tn.enicarthage.auditmanagementback.service.integration;

// TI-NF-04 : Rejet des requetes non autorisees (JwtAuthenticationFilter). Responsable : Fares
// ADAPTER : routes protegees. Pour tester un token expire, generer un token
// avec une duree de vie negative via votre JwtService et l'ajouter au test.

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityFilterIT {

    @Autowired MockMvc mockMvc;

    @Test
    @DisplayName("TI-NF-04 - Sans header Authorization -> 401")
    void sansToken() throws Exception {
        mockMvc.perform(get("/audits")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("TI-NF-04 - Token a signature alteree -> 401")
    void tokenAltere() throws Exception {
        mockMvc.perform(get("/audits")
                        .header("Authorization", "Bearer eyJhbGciOiJIUzI1NiJ9.altere.signature"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("TI-NF-04 - Role ETUDIANT sur POST /audits -> 403")
    void privilegesInsuffisants() throws Exception {
        mockMvc.perform(post("/audits")
                        .with(user("etudiant@ecole.tn").roles("ETUDIANT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }
}
