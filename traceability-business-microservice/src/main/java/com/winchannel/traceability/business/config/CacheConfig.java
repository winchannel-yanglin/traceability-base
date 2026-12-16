package com.winchannel.traceability.business.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * @author dingyanqing
 * @site spring自带缓存配置
 * @company
 * @create 2022-08-22 10:14
 */
@Configuration
@EnableCaching
public class CacheConfig {
    @Bean
    //@Primary 多源时开启
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        Caffeine<Object, Object> caffeine = Caffeine.newBuilder()
                //配置缓存失效策略 写入或者更新
                .expireAfterWrite(3, TimeUnit.MINUTES)
               /* //写入或者更新或者读取1分钟后，缓存过期并失效
                .expireAfterAccess(10, TimeUnit.MINUTES)*/
                .maximumSize(5000);
        cacheManager.setCaffeine(caffeine);
        return cacheManager;
    }


    /**
     * 配置一个CacheManager才能使用@Cacheable等注解
     *
     */
   /* @Bean
    public CacheManager cacheManager(RedisTemplate<String, Object> template) {

        // 基本配置
        RedisCacheConfiguration defaultCacheConfiguration =
                RedisCacheConfiguration
                        .defaultCacheConfig()
                        // 设置key为String
                        .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(template.getStringSerializer()))
                        // 设置value 为自动转Json的Object
                        .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(template.getValueSerializer()))
                        // 不缓存null
                        .disableCachingNullValues()
                        // 缓存数据保存1小时
                        .entryTtl(Duration.ofHours(1));

        // 构造一个redis缓存管理器
        RedisCacheManager redisCacheManager =
                RedisCacheManager.RedisCacheManagerBuilder
                        // Redis 连接工厂
                        .fromConnectionFactory(template.getConnectionFactory())
                        // 缓存配置
                        .cacheDefaults(defaultCacheConfiguration)
                        //.withCacheConfiguration("cache_user", getCacheConfigurationWithTtl(template, 60))
                        // 上面默然缓存时间是1小时，但是可以根据cacheName来设置缓存时间
                        //.withCacheConfiguration("cache_post", getCacheConfigurationWithTtl(template, 120))
                        // 配置同步修改或删除 put/evict
                        .transactionAware()
                        .build();

        return redisCacheManager;
    }
*/

}
