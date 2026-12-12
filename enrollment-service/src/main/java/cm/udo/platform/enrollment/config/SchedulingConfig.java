package cm.udo.platform.enrollment.config;

/*
 * ==========================================================================
 * SchedulingConfig : activation des taches planifiees
 * ==========================================================================
 * ROLE : Activer @Scheduled sauf en test.
 *
 * ACTIONS A MENER :
 *   1. @EnableScheduling ; desactive par spring.task.scheduling.enabled=false en profil test.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.scheduling.annotation.EnableScheduling
 *   - org.springframework.context.annotation.Configuration
 */
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ConditionalOnProperty(
        name = "spring.task.scheduling.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class SchedulingConfig {
}