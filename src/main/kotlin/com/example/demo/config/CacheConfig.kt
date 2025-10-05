package com.example.demo.config

import com.github.benmanes.caffeine.cache.Caffeine
import org.springframework.cache.CacheManager
import org.springframework.cache.annotation.EnableCaching
import org.springframework.cache.caffeine.CaffeineCacheManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Duration

@Configuration
@EnableCaching
class CacheConfig {

    @Bean
    fun cacheManager(): CacheManager {
        val cacheManager = CaffeineCacheManager("todo")
        cacheManager.setCaffeine(
            Caffeine.newBuilder()
                .maximumSize(1_000L)
                .expireAfterWrite(Duration.ofMinutes(10))
                .recordStats()
        )
        return cacheManager
    }
}