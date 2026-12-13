package cm.udo.platform.student;

/*
 * ==========================================================================
 * SecurityIntegrationTest : test d'integration securite
 * Responsable : Membre B (Sprint 3)
 * ==========================================================================
 * ROLE : Test marque @Tag("integration"), lance par le job integration du CI.
 *
 * ACTIONS A MENER :
 *   1. 401 sans jeton ; 403 sur le dossier d'un autre ; 200 sur le sien (contexte complet, profil test).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.junit.jupiter.api.Tag
 *   - org.springframework.boot.test.context.SpringBootTest
 *   - org.springframework.test.context.ActiveProfiles
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Nommer la classe *IntegrationTest si le CI filtre par nom.
 */
import cm.udo.platform.student.messaging.StudentEventPublisher;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StudentEventPublisher eventPublisher;

    private record Session(String studentId, String token) {
    }

    /** Inscription puis connexion par les vraies routes HTTP. */
    private Session registerAndLogin(String firstName) throws Exception {
        String email = firstName.toLowerCase() + "." + UUID.randomUUID().toString().substring(0, 8) + "@univ.test";

        MvcResult registered = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email, "password", "Motdepasse123",
                                "firstName", firstName, "lastName", "Test",
                                "dateOfBirth", "2002-05-14",
                                "phone", "690123456"))))
                .andExpect(status().isCreated())
                .andReturn();
        String studentId = objectMapper.readTree(registered.getResponse().getContentAsString())
                .get("studentId").asText();

        MvcResult logged = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email, "password", "Motdepasse123"))))
                .andExpect(status().isOk())
                .andReturn();
        String token = objectMapper.readTree(logged.getResponse().getContentAsString())
                .get("accessToken").asText();

        return new Session(studentId, token);
    }

    @Test
    void sans_jeton_401() throws Exception {
        mockMvc.perform(get("/api/students/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void jeton_falsifie_401() throws Exception {
        mockMvc.perform(get("/api/students/me")
                        .header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void dossier_d_un_autre_etudiant_403() throws Exception {
        Session alice = registerAndLogin("Alice");
        Session bob = registerAndLogin("Bob");

        mockMvc.perform(get("/api/students/{id}", bob.studentId())
                        .header("Authorization", "Bearer " + alice.token()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void son_propre_dossier_200() throws Exception {
        Session alice = registerAndLogin("Alice");

        mockMvc.perform(get("/api/students/{id}", alice.studentId())
                        .header("Authorization", "Bearer " + alice.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dossierStatus").value("INCOMPLETE"));
        mockMvc.perform(get("/api/students/me")
                        .header("Authorization", "Bearer " + alice.token()))
                .andExpect(status().isOk());
    }

    @Test
    void route_interne_sans_cle_401() throws Exception {
        mockMvc.perform(get("/internal/students/{id}/eligibility", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }
}