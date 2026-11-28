package cm.udo.platform.student.config;

/*
 * ==========================================================================
 * RedisCacheConfig : cache Redis du dossier etudiant
 * ==========================================================================
 * ROLE : Mettre le dossier en cache 10 minutes.
 *
 * ACTIONS A MENER :
 *   1. Activer le cache (@EnableCaching) et declarer un RedisCacheManager.
 *   2. TTL 10 minutes, prefixe de cles student: (deja dans application.yml).
 *   3. Serialiser en JSON (GenericJackson2JsonRedisSerializer).
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.cache.annotation.EnableCaching
 *   - org.springframework.data.redis.cache.RedisCacheConfiguration, RedisCacheManager
 *   - org.springframework.data.redis.serializer.RedisSerializationContext, GenericJackson2JsonRedisSerializer
 *   - java.time.Duration
 *
 * ATTENTION (eviter les conflits et les erreurs) :
 *   - Prefixe student: obligatoire pour ne pas heurter enrollment: dans le meme Redis.
 */
