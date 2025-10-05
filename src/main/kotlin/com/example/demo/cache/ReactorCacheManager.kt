package com.example.demo.cache

import org.springframework.cache.Cache
import org.springframework.cache.CacheManager
import org.springframework.stereotype.Component
import reactor.cache.CacheFlux
import reactor.cache.CacheMono
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.core.publisher.Signal
import java.time.Duration

@Component
class ReactorCacheManager(
    private val cacheManager: CacheManager
) {

    fun <T> cacheMono(
        cacheName: String,
        key: String,
        supplier: () -> Mono<T>,
        ttl: Duration = Duration.ofMinutes(10)
    ): Mono<T> {
        val cache = cacheManager.getCache(cacheName)
        val cacheMap = mutableMapOf<String, Signal<T>>()
        
        return CacheMono.lookup(
            { k -> Mono.justOrEmpty(cacheMap[k]) },
            key
        ).onCacheMissResume(supplier())
            .andWriteWith { k, signal ->
                cacheMap[k] = signal as Signal<T>
                cache?.put(key, signal.get())
                Mono.empty()
            }
    }

    fun <T> cacheFlux(
        cacheName: String,
        key: String,
        supplier: () -> Flux<T>,
        ttl: Duration = Duration.ofMinutes(10)
    ): Flux<T> {
        val cache = cacheManager.getCache(cacheName)
        val cacheMap = mutableMapOf<String, List<Signal<T>>>()
        
        return CacheFlux.lookup(
            { k -> Mono.justOrEmpty(cacheMap[k]) },
            key
        ).onCacheMissResume(supplier())
            .andWriteWith { k, signals ->
                cacheMap[k] = signals
                val values = signals.map { it.get() }
                cache?.put(key, values)
                Mono.empty()
            }
    }

    fun evictCache(cacheName: String, key: String) {
        cacheManager.getCache(cacheName)?.evict(key)
    }

    fun evictCacheByPattern(cacheName: String, pattern: String) {
        val cache = cacheManager.getCache(cacheName)
        cache?.let { c ->
            // 간단한 패턴 매칭 (실제로는 더 정교한 구현이 필요할 수 있음)
            try {
                val nativeCache = c.nativeCache
                if (nativeCache is com.github.benmanes.caffeine.cache.Cache<*, *>) {
                    nativeCache.asMap().keys.forEach { cacheKey ->
                        if (cacheKey.toString().contains(pattern)) {
                            c.evict(cacheKey)
                        }
                    }
                }
            } catch (e: Exception) {
                // 패턴 매칭 실패 시 무시
            }
        }
    }

    fun clearCache(cacheName: String) {
        cacheManager.getCache(cacheName)?.clear()
    }
}
