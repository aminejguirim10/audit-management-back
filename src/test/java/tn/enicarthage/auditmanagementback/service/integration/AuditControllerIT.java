package tn.enicarthage.auditmanagementback.service.integration;

// TI-F-02 : Creation d'audit + integrite relationnelle JPA. Responsable : Fares
// ADAPTER : routes, JSON du payload, profil de test (base de test, pas la prod !)
// Lancer   : mvn test -Dtest=AuditControllerIT

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
class AuditControllerIT {

    @Autowired MockMvc mockMvc;

    @Test
    @DisplayName("TI-F-02 - POST /audits cree un audit PLANIFIE avec cles etrangeres valides")
    void creerAudit() throws Exception {
        String payload = """
            { "titre": "Audit test TI-F-02",
              "dateDebut": "2026-12-10", "dateFin": "2026-12-20",
              "auditeurId": 1, "auditeId": 2, "typeAuditId": 1 }
            """; // ADAPTER : ids qui existent dans la base de test

        mockMvc.perform(post("/audits")
                        .with(user("auditeur@ecole.tn").roles("AUDITEUR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.statut").value("PLANIFIE"))
                .andExpect(jsonPath("$.id").exists());
    }
}
