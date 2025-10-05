package com.example.demo.cache

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.reflect.MethodSignature
import org.springframework.expression.EvaluationContext
import org.springframework.expression.Expression
import org.springframework.expression.ExpressionParser
import org.springframework.expression.spel.standard.SpelExpressionParser
import org.springframework.expression.spel.support.StandardEvaluationContext
import org.springframework.stereotype.Component
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.time.Duration

@Aspect
@Component
class ReactorCacheAspect(
    private val reactorCacheManager: ReactorCacheManager
) {

    private val expressionParser: ExpressionParser = SpelExpressionParser()

    @Around("@annotation(reactorCacheable)")
    fun handleCacheable(joinPoint: ProceedingJoinPoint, reactorCacheable: ReactorCacheable): Any? {
        val methodSignature = joinPoint.signature as MethodSignature
        val returnType = methodSignature.returnType
        
        val cacheKey = resolveKey(reactorCacheable, joinPoint)
        val ttl = Duration.ofMinutes(reactorCacheable.ttlMinutes)
        
        return when {
            Mono::class.java.isAssignableFrom(returnType) -> {
                reactorCacheManager.cacheMono(
                    cacheName = reactorCacheable.cacheName,
                    key = cacheKey,
                    supplier = { joinPoint.proceed() as Mono<*> },
                    ttl = ttl
                )
            }
            Flux::class.java.isAssignableFrom(returnType) -> {
                reactorCacheManager.cacheFlux(
                    cacheName = reactorCacheable.cacheName,
                    key = cacheKey,
                    supplier = { joinPoint.proceed() as Flux<*> },
                    ttl = ttl
                )
            }
            else -> {
                // 일반 객체의 경우 기존 캐시 로직 사용
                joinPoint.proceed()
            }
        }
    }

    @Around("@annotation(reactorCacheEvict)")
    fun handleCacheEvict(joinPoint: ProceedingJoinPoint, reactorCacheEvict: ReactorCacheEvict): Any? {
        val result = joinPoint.proceed()
        
        if (reactorCacheEvict.beforeInvocation) {
            evictCache(reactorCacheEvict, joinPoint)
        } else {
            // 결과가 Mono/Flux인 경우 완료 후 캐시 무효화
            when (result) {
                is Mono<*> -> {
                    return result.doOnSuccess { evictCache(reactorCacheEvict, joinPoint) }
                }
                is Flux<*> -> {
                    return result.doOnComplete { evictCache(reactorCacheEvict, joinPoint) }
                }
                else -> {
                    evictCache(reactorCacheEvict, joinPoint)
                }
            }
        }
        
        return result
    }

    private fun evictCache(reactorCacheEvict: ReactorCacheEvict, joinPoint: ProceedingJoinPoint) {
        if (reactorCacheEvict.allEntries) {
            reactorCacheManager.clearCache(reactorCacheEvict.cacheName)
        } else {
            val cacheKey = resolveKey(reactorCacheEvict, joinPoint)
            reactorCacheManager.evictCache(reactorCacheEvict.cacheName, cacheKey)
        }
    }

    private fun resolveKey(annotation: Any, joinPoint: ProceedingJoinPoint): String {
        val methodSignature = joinPoint.signature as MethodSignature
        val method = methodSignature.method
        val args = joinPoint.args
        val parameterNames = methodSignature.parameterNames
        
        val context = StandardEvaluationContext()
        parameterNames.forEachIndexed { index, name ->
            context.setVariable(name, args[index])
        }
        
        val keyExpression = when (annotation) {
            is ReactorCacheable -> annotation.keyExpression.ifEmpty { annotation.key }
            is ReactorCacheEvict -> annotation.keyExpression.ifEmpty { annotation.key }
            else -> ""
        }
        
        return if (keyExpression.isNotEmpty()) {
            try {
                val expression: Expression = expressionParser.parseExpression(keyExpression)
                expression.getValue(context, String::class.java) ?: keyExpression
            } catch (e: Exception) {
                keyExpression
            }
        } else {
            // 기본 키 생성
            "${method.name}_${args.joinToString("_")}"
        }
    }
}
