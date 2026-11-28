package cm.udo.platform.gateway;

/*
 * Test de fumee : verifie que le contexte Spring demarre (profil test : H2, sans Redis ni RabbitMQ).
 */
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class GatewayApplicationTests {

    @Test
    void contextLoads() {
    }
}
