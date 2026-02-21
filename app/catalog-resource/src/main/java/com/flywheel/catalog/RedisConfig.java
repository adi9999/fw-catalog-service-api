package com.flywheel.catalog;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.flywheel.catalog.commons.constants.RedisConstants;
import com.flywheel.commons.model.currency.CurrencyExchangeRate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;

import java.time.Duration;

@Configuration
public class RedisConfig {

    @Value("${spring.redis.cache.automationKey.prefix}")
    private String automationKeyPrefix;

    @Value("${spring.redis.cache.automationKey.ttlMinutes}")
    private Long automationKeyTtlMinutes;

    @Value("${spring.redis.cache.currencyCache.prefix}")
    private String currencyCacheNamePrefix;

    @Value("${spring.redis.cache.currencyCache.ttlMinutes}")
    private Long currencyCacheTtlMinutes;

    @Value("${spring.redis.cache.countryCache.prefix}")
    private String countryCacheNamePrefix;

    @Value("${spring.redis.cache.countryCache.ttlMinutes}")
    private Long countryCacheTtlMinutes;

    @Autowired
    private RedisConnectionFactory connectionFactory;

    @Bean
    @Primary
    @Qualifier("redisCacheManager")
    public CacheManager redisCacheManager() {
        RedisCacheConfiguration redisCacheConfiguration = RedisCacheConfiguration.defaultCacheConfig()
                .disableCachingNullValues()
                .entryTtl(Duration.ofMinutes(automationKeyTtlMinutes))
                .prefixKeysWith(automationKeyPrefix)
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(RedisSerializer.json()));

        return RedisCacheManager.RedisCacheManagerBuilder.fromConnectionFactory(connectionFactory)
                .cacheDefaults(redisCacheConfiguration).build();
    }

    @Bean(name = RedisConstants.REDIS_COUNTRY_CACHE_MANAGER)
    public CacheManager redisCountryCacheManager() {
        RedisCacheConfiguration redisCacheConfiguration = RedisCacheConfiguration.defaultCacheConfig()
                .disableCachingNullValues()
                .entryTtl(Duration.ofMinutes(countryCacheTtlMinutes))
                .prefixCacheNameWith(countryCacheNamePrefix)
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(RedisSerializer.json()));

        return RedisCacheManager.RedisCacheManagerBuilder.fromConnectionFactory(connectionFactory)
                .cacheDefaults(redisCacheConfiguration).build();
    }


    @Bean(name = RedisConstants.REDIS_CURRENCY_CACHE_MANAGER)
    public CacheManager redisCurrencyCacheManager() {
        // Configure the Redis cache manager with the custom ObjectMapper
        Jackson2JsonRedisSerializer<CurrencyExchangeRate> jsonRedisSerializer = new Jackson2JsonRedisSerializer<>(CurrencyExchangeRate.class);
        jsonRedisSerializer.setObjectMapper(new ObjectMapper().registerModule(new JavaTimeModule()));

        RedisCacheConfiguration redisCacheConfiguration = RedisCacheConfiguration.defaultCacheConfig()
                .disableCachingNullValues()
                .entryTtl(Duration.ofMinutes(currencyCacheTtlMinutes))
                .prefixCacheNameWith(currencyCacheNamePrefix)
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(jsonRedisSerializer)
                );

        return RedisCacheManager.RedisCacheManagerBuilder.fromConnectionFactory(connectionFactory)
                .cacheDefaults(redisCacheConfiguration).build();
    }

}
