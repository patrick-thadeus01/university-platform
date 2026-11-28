package cm.udo.platform.enrollment;

/*
 * Test de fumee : verifie que le contexte Spring demarre (profil test : H2, sans Redis ni RabbitMQ).
 */
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class EnrollmentServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
