package com.example.demo.cache

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class ReactorCacheEvict(
    val cacheName: String,
    val key: String = "",
    val keyExpression: String = "",
    val allEntries: Boolean = false,
    val beforeInvocation: Boolean = false
)
