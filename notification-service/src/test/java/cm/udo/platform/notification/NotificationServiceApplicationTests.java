package cm.udo.platform.notification;

/*
 * Test de fumee : verifie que le contexte Spring demarre (profil test : H2, sans Redis ni RabbitMQ).
 */
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class NotificationServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
