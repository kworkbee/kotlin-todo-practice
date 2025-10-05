package com.example.demo.cache

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.cache.Cache
import org.springframework.cache.CacheManager
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.test.StepVerifier

@ExtendWith(MockitoExtension::class)
class ReactorCacheManagerTest {

    @Mock
    private lateinit var cacheManager: CacheManager

    @Mock
    private lateinit var cache: Cache

    private lateinit var reactorCacheManager: ReactorCacheManager

    @BeforeEach
    fun setUp() {
        reactorCacheManager = ReactorCacheManager(cacheManager)
    }

    @Test
    fun `cacheMono should handle null cache gracefully`() {
        // Given
        val cacheName = "test"
        val key = "testKey"
        val newValue = "newValue"
        
        `when`(cacheManager.getCache(cacheName)).thenReturn(null)

        // When & Then
        StepVerifier.create(
            reactorCacheManager.cacheMono(cacheName, key, { Mono.just(newValue) })
        )
            .expectNext(newValue)
            .verifyComplete()
    }

    @Test
    fun `cacheFlux should handle null cache gracefully`() {
        // Given
        val cacheName = "test"
        val key = "testKey"
        val newItems = listOf("new1", "new2")
        
        `when`(cacheManager.getCache(cacheName)).thenReturn(null)

        // When & Then
        StepVerifier.create(
            reactorCacheManager.cacheFlux(cacheName, key, { Flux.fromIterable(newItems) })
        )
            .expectNext("new1")
            .expectNext("new2")
            .verifyComplete()
    }

    @Test
    fun `evictCache should remove cache entry`() {
        // Given
        val cacheName = "test"
        val key = "testKey"
        
        `when`(cacheManager.getCache(cacheName)).thenReturn(cache)

        // When
        reactorCacheManager.evictCache(cacheName, key)

        // Then
        verify(cache).evict(key)
    }

    @Test
    fun `evictCache should handle null cache gracefully`() {
        // Given
        val cacheName = "test"
        val key = "testKey"
        
        `when`(cacheManager.getCache(cacheName)).thenReturn(null)

        // When & Then
        reactorCacheManager.evictCache(cacheName, key)
        // Should not throw exception
    }

    @Test
    fun `clearCache should clear all cache entries`() {
        // Given
        val cacheName = "test"
        
        `when`(cacheManager.getCache(cacheName)).thenReturn(cache)

        // When
        reactorCacheManager.clearCache(cacheName)

        // Then
        verify(cache).clear()
    }

    @Test
    fun `clearCache should handle null cache gracefully`() {
        // Given
        val cacheName = "test"
        
        `when`(cacheManager.getCache(cacheName)).thenReturn(null)

        // When & Then
        reactorCacheManager.clearCache(cacheName)
        // Should not throw exception
    }
}
