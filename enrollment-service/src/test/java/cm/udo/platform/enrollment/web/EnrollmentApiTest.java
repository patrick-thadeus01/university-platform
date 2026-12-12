package cm.udo.platform.enrollment.web;

/*
 * ==========================================================================
 * EnrollmentApiTest : tests d'API
 * ==========================================================================
 * ROLE : Codes HTTP.
 *
 * ACTIONS A MENER :
 *   1. 403 sur l'inscription d'un autre etudiant.
 *   2. 409 sur doublon.
 *   3. 401 sans jeton.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.test.web.servlet.MockMvc
 *   - org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
 */
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cm.udo.platform.enrollment.config.SecurityConfig;
import cm.udo.platform.enrollment.security.InternalApiKeyFilter;
import cm.udo.platform.enrollment.security.JwtAuthFilter;
import cm.udo.platform.enrollment.service.EnrollmentService;
import cm.udo.platform.enrollment.service.PaymentOrchestrationService;
import cm.udo.platform.enrollment.web.dto.CreateEnrollmentRequest;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.ConflictException;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.ForbiddenException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EnrollmentController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class EnrollmentApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EnrollmentService enrollmentService;

    @MockitoBean
    private PaymentOrchestrationService paymentOrchestrationService;

    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

    @MockitoBean
    private InternalApiKeyFilter internalApiKeyFilter;

    @BeforeEach
    void setUpFilters() throws ServletException, IOException {
        Mockito.doAnswer(invocation -> {
            ServletRequest req = invocation.getArgument(0);
            ServletResponse res = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthFilter).doFilter(any(), any(), any());

        Mockito.doAnswer(invocation -> {
            ServletRequest req = invocation.getArgument(0);
            ServletResponse res = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(internalApiKeyFilter).doFilter(any(), any(), any());
    }

    @Test
    void shouldReturn401WhenNoTokenProvided() throws Exception {
        mockMvc.perform(get("/api/enrollments/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void shouldReturn403WhenAccessingAnotherStudentsEnrollment() throws Exception {
        UUID enrollmentId = UUID.randomUUID();
        UUID requesterStudentId = UUID.randomUUID();

        when(enrollmentService.getById(enrollmentId, requesterStudentId))
                .thenThrow(new ForbiddenException("Accès interdit à cette inscription"));

        mockMvc.perform(get("/api/enrollments/{id}", enrollmentId)
                        .with(user(requesterStudentId.toString()).roles("STUDENT")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void shouldReturn409WhenEnrollmentIsDuplicate() throws Exception {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        CreateEnrollmentRequest request = new CreateEnrollmentRequest(
                "2026-2027",
                "M1",
                List.of(courseId)
        );

        when(enrollmentService.create(
                eq(studentId),
                eq("2026-2027"),
                eq("M1"),
                eq(List.of(courseId))
        )).thenThrow(new ConflictException("Une inscription active existe déjà pour cette année académique"));

        mockMvc.perform(post("/api/enrollments")
                        .with(user(studentId.toString()).roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }
}
