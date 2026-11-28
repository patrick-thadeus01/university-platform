package cm.udo.platform.enrollment.config;

/*
 * ==========================================================================
 * RedisCacheConfig : cache Redis
 * ==========================================================================
 * ROLE : Catalogue des UE (1 h) et resultats (5 min).
 *
 * ACTIONS A MENER :
 *   1. @EnableCaching et RedisCacheManager ; TTL par cache : courses 1 h, results 5 min (valeurs dans app.cache-ttl).
 *   2. Prefixe enrollment: (deja dans application.yml).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.cache.annotation.EnableCaching
 *   - org.springframework.data.redis.cache.RedisCacheConfiguration, RedisCacheManager
 *   - java.time.Duration
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Ne JAMAIS mettre de cache sur les paiements ni sur les inscriptions.
 */
