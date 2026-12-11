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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

    private static final String PASSWORD = "Password123!";

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Value("${app.internal-api-key}")
    String internalKey;

    // Pas de RabbitMQ en test : faux émetteur d'événements
    @MockitoBean
    StudentEventPublisher studentEventPublisher;

    String idA, idB, tokenA;

    @BeforeEach
    void prepare() throws Exception {
        String emailA = "a-" + UUID.randomUUID() + "@test.cm";
        String emailB = "b-" + UUID.randomUUID() + "@test.cm";
        idA = register(emailA);
        idB = register(emailB);
        tokenA = login(emailA);
    }

    @Test
    void sansJeton_401() throws Exception {
        mockMvc.perform(get("/api/students/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void jetonInvalide_401() throws Exception {
        mockMvc.perform(get("/api/students/me")
                        .header("Authorization", "Bearer jeton.invalide.xyz"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sonPropreDossier_200() throws Exception {
        mockMvc.perform(get("/api/students/" + idA)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/students/me")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());
    }

    @Test
    void dossierDunAutreEtudiant_403() throws Exception {
        mockMvc.perform(get("/api/students/" + idB)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isForbidden());
    }

    @Test
    void autorisationAvantRecherche_403MemeSiInexistant() throws Exception {
        // S4 : le 404 n'arrive jamais avant l'autorisation
        mockMvc.perform(get("/api/students/" + UUID.randomUUID())
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isForbidden());
    }

    @Test
    void etudiantNePeutPasValiderUnDossier_403() throws Exception {
        String body = "{\"status\":\"VALIDATED\",\"comment\":\"ok\"}";
        mockMvc.perform(patch("/api/students/" + idA + "/dossier-status")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void internalSansCle_401() throws Exception {
        mockMvc.perform(get("/internal/students/" + idA + "/eligibility"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void internalAvecCle_200() throws Exception {
        mockMvc.perform(get("/internal/students/" + idA + "/eligibility")
                        .header("X-Internal-Key", internalKey))
                .andExpect(status().isOk());
    }

    // ---------- utilitaires ----------

    private String register(String email) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "email", email, "password", PASSWORD,
                "firstName", "Test", "lastName", "Etudiant",
                "dateOfBirth", "2000-01-15", "phone", "690123456"));
        MvcResult r = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(r.getResponse().getContentAsString())
                .get("studentId").asText();
    }

    private String login(String email) throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("email", email, "password", PASSWORD));
        MvcResult r = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn();
        return objectMapper.readTree(r.getResponse().getContentAsString())
                .get("accessToken").asText();
    }
}
