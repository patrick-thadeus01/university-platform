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
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
@EnableCaching
public class RedisCacheConfig {

    public static final String COURSES_CACHE = "courses";
    public static final String RESULTS_CACHE = "results";

    @Bean
    public RedisCacheManager cacheManager(
            RedisConnectionFactory connectionFactory,
            ObjectMapper objectMapper,
            @Value("${app.cache-ttl.courses:1h}") Duration coursesTtl,
            @Value("${app.cache-ttl.results:5m}") Duration resultsTtl
    ) {
        ObjectMapper redisObjectMapper = objectMapper.copy()
                .registerModule(new JavaTimeModule());

        GenericJackson2JsonRedisSerializer jsonSerializer =
                new GenericJackson2JsonRedisSerializer(redisObjectMapper);

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer())
                )
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer)
                )
                .disableCachingNullValues();

        Map<String, RedisCacheConfiguration> perCacheConfigs = Map.of(
                COURSES_CACHE, defaultConfig.entryTtl(coursesTtl),
                RESULTS_CACHE, defaultConfig.entryTtl(resultsTtl)
        );

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(perCacheConfigs)
                .transactionAware()
                .build();
    }
}