package com.example.demo.cache

import java.time.Duration

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class ReactorCacheable(
    val cacheName: String,
    val key: String = "",
    val keyExpression: String = "",
    val ttlMinutes: Long = 10
)
