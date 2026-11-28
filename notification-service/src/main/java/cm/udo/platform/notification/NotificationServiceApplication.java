package cm.udo.platform.notification;

/*
 * POINT D'ENTREE DU SERVICE notification-service
 * Seul fichier avec du code reel (necessaire pour que le service demarre,
 * que l'image Docker se construise et que le CI soit vert).
 * Ne rien ajouter ici : la logique va dans config/, service/, web/...
 */
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
