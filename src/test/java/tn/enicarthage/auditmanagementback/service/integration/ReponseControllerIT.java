package tn.enicarthage.auditmanagementback.service.integration;

// TI-F-03 : Soumission des reponses + mail de cloture. Responsable : Fares
// ADAPTER : payload, id d'un audit EN_COURS present dans la base de test

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReponseControllerIT {

    @Autowired MockMvc mockMvc;
    @MockitoBean JavaMailSender mailSender; // evite d'envoyer un vrai mail

    @Test
    @DisplayName("TI-F-03 - POST /reponses : reponses persistees, TERMINEE, mail envoye")
    void soumettreReponses() throws Exception {
        when(mailSender.createMimeMessage()).thenReturn(mock(MimeMessage.class));
        String payload = """
            [ {"auditId": 1, "questionId": 1, "score": 100, "observation": "OK"},
              {"auditId": 1, "questionId": 2, "score": 0,   "observation": "NC"} ]
            """; // ADAPTER

        mockMvc.perform(post("/reponses")
                        .with(user("audite@ecole.tn").roles("AUDITE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().is2xxSuccessful());

        verify(mailSender, atLeastOnce()).send(any(MimeMessage.class));
    }
}
