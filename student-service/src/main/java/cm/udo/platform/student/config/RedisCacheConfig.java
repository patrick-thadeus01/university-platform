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

import cm.udo.platform.student.web.dto.StudentResponse;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;

@Configuration
@EnableCaching
public class RedisCacheConfig {

    @Bean
    public RedisCacheConfiguration studentCacheConfiguration() {
        ObjectMapper mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        Jackson2JsonRedisSerializer<StudentResponse> serializer =
                new Jackson2JsonRedisSerializer<>(mapper, StudentResponse.class);

        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .prefixCacheNameWith("student:")
                .disableCachingNullValues()
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(serializer));
    }
}
